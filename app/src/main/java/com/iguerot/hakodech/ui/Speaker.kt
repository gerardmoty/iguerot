package com.iguerot.hakodech.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iguerot.hakodech.core.TextChunks
import java.util.Locale

/**
 * Lecture à voix haute avec la voix française intégrée d'Android (gratuite, hors ligne).
 * Le texte lu est exactement celui de la lettre. [highlight] donne le mot en cours
 * (plage [début, fin) dans le texte passé à [toggle]) pour le surligner.
 */
class Speaker(context: Context) {
    enum class State { IDLE, SPEAKING, PAUSED }

    var state by mutableStateOf(State.IDLE); private set
    var error by mutableStateOf<String?>(null); private set
    var highlight by mutableStateOf<Pair<Int, Int>?>(null); private set

    private val main = Handler(Looper.getMainLooper())
    private var ready = false
    private var text = ""
    private var chunks: List<Pair<Int, Int>> = emptyList()
    private var index = 0
    private var currentKey: Long = -1
    private var pendingStart = false

    private lateinit var tts: TextToSpeech

    private fun onInit(status: Int) {
        main.post {
            if (status == TextToSpeech.SUCCESS) {
                val r = tts.setLanguage(Locale.FRENCH)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    error = "La voix française n'est pas installée sur ce téléphone (Paramètres > Synthèse vocale)."
                } else {
                    ready = true
                    tts.setSpeechRate(0.95f)
                    if (pendingStart) { pendingStart = false; speakFrom(index) }
                }
            } else {
                error = "La lecture vocale n'est pas disponible sur ce téléphone."
            }
        }
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status -> onInit(status) }
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val i = utteranceId?.substringAfterLast('#')?.toIntOrNull() ?: return
                main.post { index = i }
            }
            override fun onDone(utteranceId: String?) {
                val i = utteranceId?.substringAfterLast('#')?.toIntOrNull() ?: return
                main.post {
                    if (i >= chunks.size - 1 && state == State.SPEAKING) { state = State.IDLE; index = 0; highlight = null }
                }
            }
            // Android 8+ : position du mot en cours de lecture.
            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                val i = utteranceId?.substringAfterLast('#')?.toIntOrNull() ?: return
                main.post {
                    val c = chunks.getOrNull(i) ?: return@post
                    if (state == State.SPEAKING) highlight = (c.first + start) to (c.first + end)
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { main.post { state = State.IDLE; highlight = null } }
        })
    }

    fun isFor(key: Long) = currentKey == key

    /** Lecture / pause / reprise pour le texte identifié par [key]. */
    fun toggle(key: Long, newText: String) {
        if (currentKey != key || text != newText) {
            stop()
            currentKey = key
            text = newText
            chunks = TextChunks.ranges(newText, minOf(TextToSpeech.getMaxSpeechInputLength() - 100, 1500))
            index = 0
        }
        when (state) {
            State.SPEAKING -> { tts.stop(); state = State.PAUSED }
            State.PAUSED, State.IDLE -> {
                state = State.SPEAKING
                if (ready) speakFrom(index) else pendingStart = true
            }
        }
    }

    fun stop() {
        tts.stop()
        state = State.IDLE
        index = 0
        highlight = null
        pendingStart = false
    }

    fun shutdown() { tts.stop(); tts.shutdown() }

    private fun speakFrom(start: Int) {
        if (chunks.isEmpty()) { state = State.IDLE; return }
        tts.stop()
        for (i in start until chunks.size) {
            val (a, b) = chunks[i]
            // Même longueur que l'original (\n → espace) : les positions des mots restent exactes.
            tts.speak(text.substring(a, b).replace('\n', ' '), TextToSpeech.QUEUE_ADD, null, "lettre#$i")
        }
    }
}
