package com.iguerot.hakodech.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iguerot.hakodech.core.SearchQuery
import com.iguerot.hakodech.core.Theme
import com.iguerot.hakodech.data.Letter
import com.iguerot.hakodech.data.LetterRepository
import com.iguerot.hakodech.data.NewLetters
import com.iguerot.hakodech.data.Registration
import com.iguerot.hakodech.data.Settings
import com.iguerot.hakodech.data.SourceException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class SyncState(
    val running: Boolean = false,
    val donePages: Int = 0,
    val totalPages: Int = 0,
    val error: String? = null,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val repo = LetterRepository(app)
    val settings = Settings(app)
    val speaker = VoicePlayer(app, settings)

    var showSettings by mutableStateOf(false)
    var newLetters by mutableIntStateOf(settings.newLettersBanner); private set

    // Navigation
    var tab by mutableIntStateOf(0)
    var showOhel by mutableStateOf(false)
    /** Demande d'aller à la boîte de tsedaka de l'accueil (depuis la page du Ohel). */
    var goToTsedaka by mutableStateOf(false)

    // Statistiques du corpus local
    var localLetters by mutableIntStateOf(0); private set
    var localPages by mutableIntStateOf(0); private set
    var sync by mutableStateOf(SyncState()); private set
    private var syncJob: Job? = null

    // Recherche
    var queryText by mutableStateOf(""); private set
    var activeTheme by mutableStateOf<Theme?>(null); private set
    var query by mutableStateOf(SearchQuery.EMPTY); private set
    var results by mutableStateOf<List<Letter>>(emptyList()); private set
    var resultTotal by mutableIntStateOf(0); private set
    var searching by mutableStateOf(false); private set
    var searchMessage by mutableStateOf<String?>(null); private set
    private var searchJob: Job? = null

    // Lettre ouverte
    var openLetter by mutableStateOf<Letter?>(null); private set
    var openHighlight by mutableStateOf<List<String>>(emptyList()); private set
    var openIsFavorite by mutableStateOf(false); private set

    // Roue
    var spinning by mutableStateOf(false); private set
    var wheelLetter by mutableStateOf<Letter?>(null); private set
    var wheelError by mutableStateOf<String?>(null); private set

    // Favoris / historique
    var favorites by mutableStateOf<List<Letter>>(emptyList()); private set
    var history by mutableStateOf<List<Pair<Letter, Long>>>(emptyList()); private set

    init {
        refreshStats()
        viewModelScope.launch {
            try { repo.pageIndex() } catch (e: SourceException) {}
            refreshStats()
            if (settings.registered) afterRegistration()
        }
    }

    override fun onCleared() { speaker.shutdown(); super.onCleared() }

    /** Inscription au premier lancement. */
    fun register(name: String, email: String, consent: Boolean) {
        settings.saveProfile(name, email, consent)
        viewModelScope.launch { afterRegistration() }
    }

    private suspend fun afterRegistration() {
        Registration.sendIfPending(settings)
        NewLetters.schedule(getApplication<Application>(), settings.alertsEnabled)
        try {
            NewLetters.check(getApplication<Application>())
            newLetters = settings.newLettersBanner
            refreshStats()
        } catch (e: SourceException) { }
    }

    fun setAlerts(enabled: Boolean) = NewLetters.schedule(getApplication<Application>(), enabled)

    fun dismissNewLetters() { settings.newLettersBanner = 0; newLetters = 0 }

    fun refreshStats() = viewModelScope.launch {
        val (l, p) = repo.stats()
        localLetters = l; localPages = p
    }

    // ------------------------------------------------------------ Recherche

    fun onQueryChange(text: String) {
        queryText = text
        activeTheme = null
        scheduleSearch(debounce = true)
    }

    fun onThemeClick(theme: Theme) {
        if (activeTheme == theme) { activeTheme = null; queryText = "" } else { activeTheme = theme; queryText = theme.label }
        scheduleSearch(debounce = false)
    }

    fun submitSearch() = scheduleSearch(debounce = false)

    private fun scheduleSearch(debounce: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounce) delay(300)
            runSearch()
        }
    }

    private suspend fun runSearch() {
        val q = SearchQuery.build(queryText, activeTheme)
        query = q
        searchMessage = null
        if (q.isNone) { results = emptyList(); resultTotal = 0; return }
        searching = true
        try {
            if (q.number != null) {
                val l = repo.letterByNumber(q.number)
                results = listOfNotNull(l); resultTotal = results.size
                if (l == null) searchMessage = "La lettre n°${q.number} n'a pas été trouvée dans la collection."
                refreshStats()
            } else {
                val (rows, total) = repo.search(q.match!!)
                results = rows; resultTotal = total
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SourceException) {
            results = emptyList(); resultTotal = 0; searchMessage = e.message
        } finally {
            searching = false
        }
    }

    // ------------------------------------------------------------ Synchronisation

    fun startSync() {
        if (syncJob?.isActive == true) return
        syncJob = viewModelScope.launch {
            sync = SyncState(running = true)
            try {
                repo.syncAll { done, total, letters ->
                    sync = SyncState(running = true, donePages = done, totalPages = total)
                    localLetters = letters; localPages = done
                }
                sync = sync.copy(running = false)
            } catch (e: CancellationException) {
                sync = sync.copy(running = false)
                throw e
            } catch (e: SourceException) {
                sync = sync.copy(running = false, error = e.message)
            }
            refreshStats()
            if (!query.isNone) runSearch()
        }
    }

    fun stopSync() { syncJob?.cancel() }

    // ------------------------------------------------------------ Lettre

    fun open(letter: Letter, highlight: List<String> = emptyList()) {
        if (openLetter?.id != letter.id) speaker.stop()
        openLetter = letter
        openHighlight = highlight
        viewModelScope.launch {
            repo.addHistory(letter.id)
            openIsFavorite = repo.isFavorite(letter.id)
        }
    }

    fun closeLetter() {
        speaker.stop()
        openLetter = null
        loadLists()
    }

    fun toggleFavorite() {
        val l = openLetter ?: return
        val newValue = !openIsFavorite
        openIsFavorite = newValue
        viewModelScope.launch { repo.setFavorite(l.id, newValue); loadLists() }
    }

    fun removeFavorite(l: Letter) = viewModelScope.launch { repo.setFavorite(l.id, false); loadLists() }

    fun loadLists() = viewModelScope.launch {
        favorites = repo.favorites()
        history = repo.history()
    }

    fun clearHistory() = viewModelScope.launch { repo.clearHistory(); loadLists() }

    // ------------------------------------------------------------ Roue

    /** Lance le tirage ; l'animation dure au moins [minMillis] pour que la roue tourne joliment. */
    fun spin(minMillis: Long) {
        if (spinning) return
        spinning = true
        wheelError = null
        wheelLetter = null
        viewModelScope.launch {
            val start = System.currentTimeMillis()
            try {
                val l = repo.randomLetter()
                val rest = minMillis - (System.currentTimeMillis() - start)
                if (rest > 0) delay(rest)
                wheelLetter = l
                refreshStats()
            } catch (e: SourceException) {
                wheelError = e.message
            } finally {
                spinning = false
            }
        }
    }
}
