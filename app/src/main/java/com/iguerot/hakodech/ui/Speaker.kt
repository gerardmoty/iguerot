package com.iguerot.hakodech.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Lecture à voix haute avec la voix française intégrée d'Android (gratuite, hors ligne).
 * Le texte lu est exactement celui de la lettre, découpé en passages pour la pause/reprise.
 */
class Speaker(context: Context) {
    enum class State { IDLE, SPEAKING, PAUSED }

    var state by mutableStateOf(State.IDLE); private set
    var error by mutableStateOf<String?>(null); private set

    private val main = Handler(Looper.getMainLooper())
    private var ready = false
    private var chunks: List<String> = emptyList()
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
                main.post { if (i >= chunks.size - 1 && state == State.SPEAKING) { state = State.IDLE; index = 0 } }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { main.post { state = State.IDLE } }
        })
    }

    fun isFor(key: Long) = currentKey == key

    /** Lecture / pause / reprise pour le texte identifié par [key]. */
    fun toggle(key: Long, text: String) {
        if (currentKey != key) {
            stop()
            currentKey = key
            chunks = split(text)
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
        pendingStart = false
    }

    fun shutdown() { tts.stop(); tts.shutdown() }

    private fun speakFrom(start: Int) {
        if (chunks.isEmpty()) { state = State.IDLE; return }
        tts.stop()
        for (i in start until chunks.size) {
            tts.speak(chunks[i], TextToSpeech.QUEUE_ADD, null, "lettre#$i")
        }
    }

    private fun split(text: String): List<String> {
        val max = minOf(TextToSpeech.getMaxSpeechInputLength() - 100, 1500)
        val out = ArrayList<String>()
        for (para in text.split(Regex("\n\\s*\n"))) {
            var p = para.replace('\n', ' ').trim()
            while (p.length > max) {
                var cut = p.lastIndexOf(". ", max)
                if (cut < max / 3) cut = p.lastIndexOf(' ', max)
                if (cut <= 0) cut = max
                out.add(p.substring(0, cut + 1).trim())
                p = p.substring(cut + 1).trim()
            }
            if (p.isNotEmpty()) out.add(p)
        }
        return out
    }
}
