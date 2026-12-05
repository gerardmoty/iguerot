package com.iguerot.hakodech.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iguerot.hakodech.Config
import com.iguerot.hakodech.core.TextChunks
import com.iguerot.hakodech.data.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Lecture des lettres avec la voix « Aurore » via le serveur vocal Firebase (Rappelle-moi).
 * - Le texte est découpé en morceaux (fins de phrase, ≤ 2 400 caractères) ; chaque morceau audio
 *   est gardé sur le téléphone : une lettre déjà écoutée se relit sans Internet et sans frais.
 * - [highlight] : phrase en cours (Aurore) ou mot en cours (voix du téléphone), pour le surligner.
 * - Pause / reprise / arrêt.
 * - Sans connexion, serveur non configuré ou erreur : voix du téléphone ([Speaker]).
 */
class VoicePlayer(private val context: Context, private val settings: Settings) {

    var state by mutableStateOf(Speaker.State.IDLE); private set
    var loading by mutableStateOf(false); private set
    var notice by mutableStateOf<String?>(null); private set
    /** true quand c'est la voix du téléphone qui lit. */
    var usingFallback by mutableStateOf(false); private set
    private var auroraHighlight by mutableStateOf<Pair<Int, Int>?>(null)

    /** Mot en cours de lecture, quelle que soit la voix. */
    val highlight: Pair<Int, Int>?
        get() = if (usingFallback) fallback.highlight?.let { (it.first + fallbackOffset) to (it.second + fallbackOffset) }
                else auroraHighlight

    val error: String? get() = notice ?: if (usingFallback) fallback.error else null

    private val fallback = Speaker(context)
    private var fallbackOffset = 0

    /** Filet de sécurité : aucune erreur de lecture ne doit fermer l'application. */
    private val scope = MainScope() + CoroutineExceptionHandler { _, _ ->
        loading = false; state = Speaker.State.IDLE
    }
    private var serverDown = false
    private var serverDownAt = 0L
    private val cacheDir = File(context.filesDir, "voix-aurore").apply { mkdirs() }

    private var currentKey: Long = -1
    private var text = ""
    private var ranges: List<Pair<Int, Int>> = emptyList()
    private var index = 0
    private var player: MediaPlayer? = null
    private var job: Job? = null
    private var syncJob: Job? = null

    fun isFor(key: Long) = currentKey == key

    private val aurorePossible: Boolean
        get() {
            // Nouvel essai du serveur une minute après une panne.
            if (serverDown && System.currentTimeMillis() - serverDownAt > 60_000) serverDown = false
            return settings.useAurore && Config.VOIX_URL.isNotBlank() && !serverDown
        }

    fun toggle(key: Long, newText: String) {
        if (currentKey != key || text != newText) {
            stop()
            currentKey = key
            text = newText
            ranges = TextChunks.ranges(newText, Config.VOIX_MAX_CARACTERES)
            index = 0
            notice = null
        }
        if (usingFallback || !aurorePossible) {
            if (!usingFallback && notice == null) {
                notice = when {
                    !settings.useAurore -> "Voix Aurore désactivée dans les réglages : voix du téléphone."
                    Config.VOIX_URL.isBlank() -> "Serveur vocal non configuré : voix du téléphone."
                    else -> "Voix Aurore indisponible pour le moment : voix du téléphone."
                }
            }
            startFallback(0)
            return
        }
        when (state) {
            Speaker.State.SPEAKING -> { player?.pause(); state = Speaker.State.PAUSED }
            Speaker.State.PAUSED -> {
                val p = player
                if (p != null) { p.start(); state = Speaker.State.SPEAKING } else playFrom(index)
            }
            Speaker.State.IDLE -> playFrom(index)
        }
    }

    fun stop() {
        job?.cancel(); job = null
        player?.release(); player = null
        fallback.stop()
        syncJob?.cancel(); syncJob = null
        usingFallback = false
        state = Speaker.State.IDLE
        loading = false
        auroraHighlight = null
        index = 0
    }

    fun shutdown() { stop(); fallback.shutdown(); scope.cancel() }

    // ------------------------------------------------------------ voix du téléphone (secours)

    private fun startFallback(fromChar: Int) {
        if (!usingFallback) {
            usingFallback = true
            fallbackOffset = fromChar
            fallback.toggle(currentKey, text.substring(fromChar))
        } else {
            fallback.toggle(currentKey, text.substring(fallbackOffset))
        }
        syncJob?.cancel()
        syncJob = scope.launch {
            while (usingFallback && isActive) {
                state = fallback.state
                delay(200)
            }
        }
    }

    // ------------------------------------------------------------ lecture Aurore

    private class Passage(val audio: File)

    private fun playFrom(start: Int) {
        job?.cancel()
        state = Speaker.State.SPEAKING
        job = scope.launch {
            try {
                // supervisorScope : une erreur réseau reste ici (rattrapée plus bas)
                // au lieu de remonter et de fermer l'application.
                supervisorScope {
                    var i = start
                    var next = async(Dispatchers.IO) { passageFor(i) }
                    while (i < ranges.size) {
                        loading = !cached(i)
                        val passage = next.await()
                        loading = false
                        index = i
                        if (i + 1 < ranges.size) { val n = i + 1; next = async(Dispatchers.IO) { passageFor(n) } }
                        playPassage(i, passage)
                        i++
                    }
                }
                state = Speaker.State.IDLE
                auroraHighlight = null
                index = 0
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loading = false
                player?.release(); player = null
                auroraHighlight = null
                state = Speaker.State.IDLE
                serverDown = true
                serverDownAt = System.currentTimeMillis()
                notice = if (!online()) "Pas de connexion : lecture avec la voix du téléphone."
                         else "Voix Aurore indisponible (${e.message ?: e.javaClass.simpleName}) : lecture avec la voix du téléphone."
                startFallback(ranges.getOrNull(index)?.first ?: 0)
            }
        }
    }

    /** Joue un passage et attend la fin, en suivant le mot prononcé. */
    private suspend fun playPassage(i: Int, passage: Passage) {
        val (rangeStart, rangeEnd) = ranges[i]
        val partText = text.substring(rangeStart, rangeEnd)
        val sentences = TextChunks.sentences(partText)
        val ticker = scope.launch {
            while (isActive) {
                val p = player
                if (p != null && state == Speaker.State.SPEAKING && sentences.isNotEmpty()) {
                    val pos = try { p.currentPosition } catch (e: Exception) { -1 }
                    val dur = try { p.duration } catch (e: Exception) { -1 }
                    if (pos >= 0 && dur > 0) {
                        // Le serveur ne donne pas le minutage des mots : on estime la phrase en cours
                        // d'après l'avancement de l'audio.
                        val c = (partText.length.toLong() * pos / dur).toInt().coerceIn(0, partText.length - 1)
                        val sent = sentences.firstOrNull { c < it.second } ?: sentences.last()
                        auroraHighlight = (rangeStart + sent.first) to (rangeStart + sent.second)
                    }
                }
                delay(150)
            }
        }
        try {
            suspendCancellableCoroutine<Unit> { cont ->
                val mp = MediaPlayer()
                player?.release()
                player = mp
                mp.setAudioAttributes(
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
                )
                mp.setDataSource(passage.audio.absolutePath)
                mp.setOnCompletionListener { if (cont.isActive) cont.resumeWith(Result.success(Unit)) }
                mp.setOnErrorListener { _, _, _ ->
                    passage.audio.delete()
                    if (cont.isActive) cont.resumeWith(Result.failure(IllegalStateException("lecture audio")))
                    true
                }
                mp.prepare()
                if (state == Speaker.State.SPEAKING) mp.start()
                cont.invokeOnCancellation { try { mp.release() } catch (e: Exception) { } }
            }
        } finally {
            ticker.cancel()
        }
    }

    private fun keyFor(i: Int): String {
        val (a, b) = ranges[i]
        val md = MessageDigest.getInstance("SHA-256")
            .digest("fb1|${Config.VOIX_URL}|${text.substring(a, b)}".toByteArray())
        return md.joinToString("") { "%02x".format(it) }
    }

    private fun cached(i: Int) = File(cacheDir, keyFor(i) + ".mp3").let { it.exists() && it.length() > 0 }

    /** Morceau i : depuis le téléphone s'il a déjà été écouté, sinon depuis le serveur vocal. */
    private suspend fun passageFor(i: Int): Passage = withContext(Dispatchers.IO) {
        val audio = File(cacheDir, keyFor(i) + ".mp3")
        if (!(audio.exists() && audio.length() > 0)) {
            val (a, b) = ranges[i]
            download(JSONObject().put("text", text.substring(a, b)).toString(), audio)
            prune()
        }
        audio.setLastModified(System.currentTimeMillis())
        Passage(audio)
    }

    /** Envoie le texte au serveur vocal et écrit le MP3 reçu dans [audio]. Erreur détaillée sinon. */
    private fun download(body: String, audio: File) {
        val conn = (URL(Config.VOIX_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 90_000
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code != 200) {
                val detail = try { conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "" } catch (e: Exception) { "" }
                throw IllegalStateException("serveur vocal HTTP $code ${detail.take(300)}")
            }
            val type = conn.contentType ?: ""
            if (type.contains("json") || type.contains("html")) {
                val detail = conn.inputStream.bufferedReader().use { it.readText() }.take(300)
                throw IllegalStateException("réponse inattendue ($type) $detail")
            }
            val tmp = File(cacheDir, audio.name + ".part")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            if (tmp.length() < 1000) { tmp.delete(); throw IllegalStateException("audio vide (${tmp.length()} octets)") }
            audio.delete()
            if (!tmp.renameTo(audio)) throw IllegalStateException("écriture du fichier audio impossible")
        } finally { conn.disconnect() }
    }

    var testing by mutableStateOf(false); private set
    var testResult by mutableStateOf<String?>(null); private set

    /** Essai complet de la voix Aurore, avec le résultat exact affiché dans les réglages. */
    fun runTest() {
        if (testing) return
        testing = true
        testResult = "Essai en cours… (adresse : ${Config.VOIX_URL})"
        scope.launch {
            val msg = try {
                if (Config.VOIX_URL.isBlank()) throw IllegalStateException("adresse du serveur vide dans Config.kt")
                val audio = File(cacheDir, "essai.mp3")
                val body = JSONObject().put("text", "Bonjour. Ceci est un essai de la voix Aurore pour l'application Iguerot Hakodech.").toString()
                withContext(Dispatchers.IO) { download(body, audio) }
                stop()
                val mp = MediaPlayer()
                player = mp
                mp.setDataSource(audio.absolutePath)
                mp.setOnCompletionListener { it.release(); if (player === it) player = null }
                mp.prepare(); mp.start()
                serverDown = false
                "✓ Aurore fonctionne (${audio.length() / 1024} Ko reçus). Tu devrais l'entendre maintenant."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "✗ Échec : ${e.javaClass.simpleName} — ${e.message ?: "sans détail"}"
            }
            testResult = msg
            testing = false
        }
    }

    /** Limite le cache local à ~300 Mo (les plus anciens passages sont effacés). */
    private fun prune() {
        val files = cacheDir.listFiles { x -> x.name.endsWith(".mp3") }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() }
        for (f in files) {
            if (total < 300L * 1024 * 1024) break
            total -= f.length(); f.delete()
        }
    }

    private fun online(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
