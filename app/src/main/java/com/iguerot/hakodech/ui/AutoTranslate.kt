package com.iguerot.hakodech.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Traduction automatique français → anglais, faite sur le téléphone (Google ML Kit).
 * Le modèle (~30 Mo) est téléchargé une seule fois ; ensuite tout marche hors ligne.
 * Le texte français d'origine reste toujours affiché sous la traduction.
 */
object AutoTranslate {
    private val translator: Translator by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.FRENCH)
                .setTargetLanguage(TranslateLanguage.ENGLISH)
                .build()
        )
    }
    private val cache = HashMap<Long, String>()

    fun cached(id: Long): String? = cache[id]

    suspend fun translate(id: Long, text: String): String {
        cache[id]?.let { return it }
        suspendCancellableCoroutine<Unit> { c ->
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                .addOnSuccessListener { c.resume(Unit) }
                .addOnFailureListener { c.resumeWithException(it) }
        }
        // Paragraphe par paragraphe : plus fiable sur les longues lettres.
        val out = text.split("\n").map { p ->
            if (p.isBlank()) p else suspendCancellableCoroutine<String> { c ->
                translator.translate(p)
                    .addOnSuccessListener { c.resume(it) }
                    .addOnFailureListener { c.resumeWithException(it) }
            }
        }.joinToString("\n")
        cache[id] = out
        return out
    }
}

/** Carte « English — automatic translation », affichée au-dessus du texte français. */
@Composable
fun EnglishTranslationCard(id: Long, french: String, fontSize: Float) {
    var english by remember(id) { mutableStateOf(AutoTranslate.cached(id)) }
    var error by remember(id) { mutableStateOf<String?>(null) }
    LaunchedEffect(id) {
        if (english == null) {
            try {
                english = AutoTranslate.translate(id, french)
            } catch (e: Exception) {
                error = "The automatic translation is not available right now (an Internet connection is needed the first time)."
            }
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, GoldBrush)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("ENGLISH — AUTOMATIC TRANSLATION", color = GoldDeep, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
            Text(
                "Machine translation of the French text below. It may contain errors: the French translation (koulam.app) is the reference.",
                color = Muted, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            when {
                english != null -> SelectionContainer {
                    Text(
                        english!!, color = Ink, fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.55f).sp, fontFamily = FontFamily.Serif
                    )
                }
                error != null -> Text(error!!, color = Color(0xFF9E3D32), fontSize = 13.sp)
                else -> {
                    Text("Automatic translation in progress…", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold, trackColor = GoldLight)
                }
            }
        }
    }
}
