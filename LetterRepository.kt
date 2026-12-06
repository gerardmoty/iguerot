package com.iguerot.hakodech.data

import android.content.Context
import com.iguerot.hakodech.core.KoulamParser
import com.iguerot.hakodech.core.PageEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.io.IOException
import kotlin.coroutines.coroutineContext
import kotlin.random.Random

open class SourceException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** La page a bien été reçue mais aucune lettre n'y a été reconnue. */
class ParseException(message: String) : SourceException(message)

/**
 * Accès aux lettres : la source unique est https://koulam.app/iguerot/.
 * Chaque page consultée est analysée puis conservée sur le téléphone pour la recherche
 * hors ligne. Aucun texte n'est écrit ou complété par l'application.
 */
class LetterRepository(context: Context) {

    val db = LetterDatabase(context.applicationContext)

    companion object {
        const val TOTAL_PAGES_FALLBACK = 448
        const val ANNOUNCED_LETTERS = 8945
        private const val USER_AGENT = "Mozilla/5.0 (Linux; Android) IguerotHakodech/2.0"
    }

    private suspend fun download(url: String): String = withContext(Dispatchers.IO) {
        var last: Exception? = null
        repeat(3) { attempt ->
            try {
                return@withContext Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(25_000)
                    .maxBodySize(0)
                    .execute()
                    .body()
            } catch (e: IOException) {
                last = e
                delay(800L * (attempt + 1))
            }
        }
        throw SourceException("Impossible de joindre koulam.app. Vérifie la connexion Internet.", last)
    }

    /** Sommaire des 448 pages (avec plages de numéros). Mis en cache. */
    suspend fun pageIndex(forceRefresh: Boolean = false): List<PageEntry> {
        val cached = withContext(Dispatchers.IO) { db.pageEntries() }
        if (cached.size >= 400 && !forceRefresh) return cached
        val html = download(KoulamParser.BASE)
        val entries = withContext(Dispatchers.Default) { KoulamParser.parseIndex(html) }
        if (entries.isEmpty()) {
            if (cached.isNotEmpty()) return cached
            throw SourceException("Le sommaire de koulam.app n'a pas pu être lu (structure inattendue).")
        }
        withContext(Dispatchers.IO) { db.savePageIndex(entries) }
        return entries
    }

    /** Lettres d'une page : depuis le téléphone si déjà téléchargée, sinon depuis koulam.app. */
    suspend fun page(page: Int, forceRefresh: Boolean = false): List<Letter> {
        if (!forceRefresh) {
            val local = withContext(Dispatchers.IO) { db.lettersOfPage(page) }
            if (local.isNotEmpty()) return local
        }
        val html = download(KoulamParser.pageUrl(page))
        val parsed = withContext(Dispatchers.Default) { KoulamParser.parsePage(html, page) }
        if (parsed.isEmpty()) {
            throw ParseException("Aucune lettre reconnue sur la page $page (${KoulamParser.pageUrl(page)}). Ouvre-la directement sur koulam.app.")
        }
        withContext(Dispatchers.IO) { db.savePage(page, parsed) }
        return withContext(Dispatchers.IO) { db.lettersOfPage(page) }
    }

    /** Lettre par numéro : cherche localement, sinon télécharge la page qui la contient. */
    suspend fun letterByNumber(number: Int): Letter? {
        withContext(Dispatchers.IO) { db.lettersByNumber(number) }.firstOrNull()?.let { return it }
        var p = withContext(Dispatchers.IO) { db.pageForNumber(number) }
        if (p == null) {
            pageIndex()
            p = withContext(Dispatchers.IO) { db.pageForNumber(number) } ?: return null
        }
        return page(p).firstOrNull { it.numbered && it.number == number }
    }

    /**
     * Tirage d'une lettre individuelle, uniforme sur l'ensemble des lettres numérotées :
     * on tire un numéro dans le total des plages du sommaire, on trouve sa page,
     * puis une lettre de cette page. Hors ligne : tirage parmi les lettres déjà téléchargées.
     */
    suspend fun randomLetter(): Letter {
        val index = try { pageIndex() } catch (e: SourceException) { emptyList() }
        val ranged = index.filter { it.first != null && it.last != null && it.last >= it.first }
        if (ranged.isNotEmpty()) {
            try {
                val total = ranged.sumOf { it.last!! - it.first!! + 1 }
                var r = Random.nextInt(total)
                val chosen = ranged.first { e -> val n = e.last!! - e.first!! + 1; if (r < n) true else { r -= n; false } }
                val letters = page(chosen.page).filter { it.numbered }
                if (letters.isNotEmpty()) {
                    val target = chosen.first!! + r
                    return letters.firstOrNull { it.number == target } ?: letters.random()
                }
            } catch (e: SourceException) { /* hors ligne : repli ci-dessous */ }
        }
        return withContext(Dispatchers.IO) { db.randomLetter() }
            ?: throw SourceException("Pas de connexion et aucune lettre encore enregistrée sur le téléphone.")
    }

    /** Téléchargement de toute la collection pour la recherche hors ligne (reprend là où il s'était arrêté). */
    suspend fun syncAll(onProgress: (done: Int, total: Int, letters: Int) -> Unit) {
        val index = pageIndex()
        val pages = index.map { it.page }.ifEmpty { (1..TOTAL_PAGES_FALLBACK).toList() }
        val already = withContext(Dispatchers.IO) { db.fetchedPages() }
        var done = pages.count { it in already }
        var errors = 0
        onProgress(done, pages.size, withContext(Dispatchers.IO) { db.letterCount() })
        for (p in pages) {
            if (p in already) continue
            coroutineContext.ensureActive()
            try {
                page(p, forceRefresh = true)
                errors = 0
            } catch (e: ParseException) {
                // Page lue mais sans lettre reconnaissable : on la marque pour ne pas bloquer la reprise.
                withContext(Dispatchers.IO) { db.savePage(p, emptyList()) }
            } catch (e: SourceException) {
                errors++
                if (errors >= 5) throw e
            }
            done++
            onProgress(done, pages.size, withContext(Dispatchers.IO) { db.letterCount() })
            delay(250) // rester courtois envers le serveur source
        }
    }

    suspend fun search(match: String, limit: Int = 300) = withContext(Dispatchers.IO) { db.search(match, limit) }
    suspend fun favorites() = withContext(Dispatchers.IO) { db.favorites() }
    suspend fun history() = withContext(Dispatchers.IO) { db.history() }
    suspend fun isFavorite(id: Long) = withContext(Dispatchers.IO) { db.isFavorite(id) }
    suspend fun setFavorite(id: Long, fav: Boolean) = withContext(Dispatchers.IO) { db.setFavorite(id, fav) }
    suspend fun addHistory(id: Long) = withContext(Dispatchers.IO) { db.addHistory(id) }
    suspend fun clearHistory() = withContext(Dispatchers.IO) { db.clearHistory() }
    suspend fun stats(): Pair<Int, Int> = withContext(Dispatchers.IO) { db.letterCount() to db.fetchedPages().size }
}
