package com.iguerot.hakodech.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iguerot.hakodech.Config
import com.iguerot.hakodech.data.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.plus
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Lecture des lettres avec la voix « Aurore » (ElevenLabs) via le serveur vocal sécurisé.
 * - Le texte est découpé en passages (paragraphes) ; chaque passage est mis en cache
 *   sur le téléphone : une lettre déjà écoutée se relit sans Internet et sans frais.
 * - Pause / reprise / arrêt.
 * - Sans connexion, serveur non configuré ou erreur : bascule automatique sur la voix
 *   du téléphone ([Speaker]).
 */
class VoicePlayer(private val context: Context, private val settings: Settings) {

    var state by mutableStateOf(Speaker.State.IDLE); private set
    var loading by mutableStateOf(false); private set
    var notice by mutableStateOf<String?>(null); private set
    /** true quand c'est la voix du téléphone qui lit. */
    var usingFallback by mutableStateOf(false); private set

    val error: String? get() = notice ?: if (usingFallback) fallback.error else null

    private val fallback = Speaker(context)
    /** Filet de sécurité : aucune erreur de lecture ne doit fermer l'application. */
    private val scope = MainScope() + CoroutineExceptionHandler { _, _ ->
        loading = false; state = Speaker.State.IDLE
    }
    /** Serveur vocal injoignable pendant cette session : on passe directement à la voix du téléphone. */
    private var serverDown = false
    private val cacheDir = File(context.filesDir, "voix-aurore").apply { mkdirs() }

    private var currentKey: Long = -1
    private var parts: List<String> = emptyList()
    private var index = 0
    private var player: MediaPlayer? = null
    private var job: Job? = null
    private var currentText = ""
    private var syncJob: Job? = null

    fun isFor(key: Long) = currentKey == key

    private val aurorePossible get() = settings.useAurore && Config.VOIX_URL.isNotBlank() && !serverDown

    fun toggle(key: Long, text: String) {
        if (currentKey != key) {
            stop()
            currentKey = key
            currentText = text
            parts = split(text)
            index = 0
            usingFallback = false
            notice = null
        }
        if (usingFallback || !aurorePossible) {
            usingFallback = true
            fallback.toggle(key, text)
            syncFromFallback()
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
        index = 0
    }

    fun shutdown() { stop(); fallback.shutdown(); scope.cancel() }

    // ------------------------------------------------------------ lecture Aurore

    private fun playFrom(start: Int) {
        job?.cancel()
        state = Speaker.State.SPEAKING
        job = scope.launch {
            try {
                // supervisorScope : une erreur réseau reste dans ce bloc (rattrapée plus bas)
                // au lieu de remonter et de fermer l'application.
                supervisorScope {
                    var i = start
                    var nextFile = async(Dispatchers.IO) { audioFor(i) }
                    while (i < parts.size) {
                        loading = !cached(i)
                        val file = nextFile.await()
                        loading = false
                        index = i
                        // Préparer le passage suivant pendant la lecture de celui-ci.
                        if (i + 1 < parts.size) { val n = i + 1; nextFile = async(Dispatchers.IO) { audioFor(n) } }
                        playFile(file)
                        i++
                    }
                }
                state = Speaker.State.IDLE
                index = 0
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Pas de connexion ou serveur indisponible : voix du téléphone.
                loading = false
                player?.release(); player = null
                state = Speaker.State.IDLE
                usingFallback = true
                serverDown = true
                notice = if (!online()) "Pas de connexion : lecture avec la voix du téléphone."
                         else "Voix Aurore momentanément indisponible : lecture avec la voix du téléphone."
                val rest = parts.drop(index).joinToString("\n\n")
                fallback.toggle(currentKey, rest.ifBlank { currentText })
                syncFromFallback()
            }
        }
    }

    /** Joue un fichier et attend la fin (ou la pause suivie d'une reprise). */
    private suspend fun playFile(file: File) {
        kotlinx.coroutines.suspendCancellableCoroutine<Unit> { cont ->
            val mp = MediaPlayer()
            player?.release()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
            )
            mp.setDataSource(file.absolutePath)
            mp.setOnCompletionListener { if (cont.isActive) cont.resumeWith(Result.success(Unit)) }
            mp.setOnErrorListener { _, _, _ ->
                file.delete()
                if (cont.isActive) cont.resumeWith(Result.failure(IllegalStateException("lecture audio")))
                true
            }
            mp.prepare()
            if (state == Speaker.State.SPEAKING) mp.start()
            cont.invokeOnCancellation { try { mp.release() } catch (e: Exception) { } }
        }
    }

    private fun keyFor(i: Int): String {
        val prev = parts.getOrNull(i - 1)?.takeLast(400) ?: ""
        val next = parts.getOrNull(i + 1)?.take(400) ?: ""
        val md = MessageDigest.getInstance("SHA-256").digest("v1|$prev|${parts[i]}|$next".toByteArray())
        return md.joinToString("") { "%02x".format(it) }
    }

    private fun cached(i: Int) = File(cacheDir, keyFor(i) + ".mp3").let { it.exists() && it.length() > 0 }

    /** Fichier audio du passage i : depuis le cache du téléphone, sinon depuis le serveur vocal. */
    private suspend fun audioFor(i: Int): File = withContext(Dispatchers.IO) {
        val f = File(cacheDir, keyFor(i) + ".mp3")
        if (f.exists() && f.length() > 0) { f.setLastModified(System.currentTimeMillis()); return@withContext f }
        val body = JSONObject().apply {
            put("text", parts[i])
            parts.getOrNull(i - 1)?.let { put("previous_text", it.takeLast(400)) }
            parts.getOrNull(i + 1)?.let { put("next_text", it.take(400)) }
        }.toString()
        val conn = (URL(Config.VOIX_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 60_000
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("x-app-token", Config.VOIX_TOKEN)
        }
        try {
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode != 200) throw IllegalStateException("serveur vocal ${conn.responseCode}")
            val tmp = File(cacheDir, f.name + ".part")
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            if (tmp.length() < 1000) { tmp.delete(); throw IllegalStateException("audio vide") }
            tmp.renameTo(f)
        } finally { conn.disconnect() }
        prune()
        f
    }

    /** Limite le cache local à ~300 Mo (les plus anciens passages sont effacés). */
    private fun prune() {
        val files = cacheDir.listFiles { x -> x.name.endsWith(".mp3") }?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() }
        for (f in files) { if (total < 300L * 1024 * 1024) break; total -= f.length(); f.delete() }
    }

    private fun online(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Reflète l'état de la voix du téléphone quand elle sert de secours. */
    private fun syncFromFallback() {
        syncJob?.cancel()
        syncJob = scope.launch {
            while (usingFallback && currentKey >= 0) {
                state = fallback.state
                kotlinx.coroutines.delay(250)
            }
        }
    }

    /** Passages d'environ 2 000 caractères maximum, coupés aux paragraphes puis aux phrases. */
    private fun split(text: String): List<String> {
        val max = 2000
        val out = ArrayList<String>()
        var buf = StringBuilder()
        fun flush() { if (buf.isNotBlank()) out.add(buf.toString().trim()); buf = StringBuilder() }
        for (para in text.split(Regex("\n\\s*\n")).map { it.replace('\n', ' ').trim() }.filter { it.isNotEmpty() }) {
            if (para.length > max) {
                flush()
                var p = para
                while (p.length > max) {
                    var cut = p.lastIndexOf(". ", max)
                    if (cut < max / 3) cut = p.lastIndexOf(' ', max)
                    if (cut <= 0) cut = max
                    out.add(p.substring(0, cut + 1).trim()); p = p.substring(cut + 1).trim()
                }
                if (p.isNotEmpty()) buf.append(p)
            } else {
                if (buf.length + para.length + 2 > max) flush()
                if (buf.isNotEmpty()) buf.append("\n\n")
                buf.append(para)
            }
        }
        flush()
        return out
    }
}
