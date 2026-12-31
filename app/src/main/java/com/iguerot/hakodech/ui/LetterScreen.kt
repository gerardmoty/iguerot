package com.iguerot.hakodech.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import com.iguerot.hakodech.data.Letter
import com.iguerot.hakodech.data.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LetterScreen(
    letter: Letter,
    highlightTerms: List<String>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    settings: Settings,
    speaker: VoicePlayer,
) {
    val uri = LocalUriHandler.current
    val context = LocalContext.current
    val fontSize = settings.textSize
    val body = remember(letter.id, highlightTerms) { highlightedTerms(letter.body, highlightTerms) }

    // Mot en cours de lecture (le texte lu commence par la date, puis une ligne vide, puis le corps).
    val spokenShift = if (letter.date.isNotBlank()) letter.date.length + 2 else 0
    val reading = if (speaker.isFor(letter.id) && speaker.state == Speaker.State.SPEAKING) speaker.highlight else null
    val bodyRange = reading?.let { (it.first - spokenShift) to (it.second - spokenShift) }
        ?.takeIf { it.first >= 0 && it.second <= letter.body.length && it.second > it.first }
    val shown = if (bodyRange == null) body else buildAnnotatedString {
        append(body)
        addStyle(
            SpanStyle(background = Gold.copy(alpha = .55f), color = ForestDark, fontWeight = FontWeight.Bold),
            bodyRange.first, bodyRange.second
        )
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val requester = remember { BringIntoViewRequester() }
    val readingLine = layout?.let { l -> bodyRange?.let { r -> if (r.first < l.layoutInput.text.length) l.getLineForOffset(r.first) else null } }
    // La page suit la lecture : la ligne lue reste visible.
    LaunchedEffect(readingLine) {
        val l = layout ?: return@LaunchedEffect
        val line = readingLine ?: return@LaunchedEffect
        requester.bringIntoView(Rect(0f, l.getLineTop(line) - 150f, l.size.width.toFloat(), l.getLineBottom(line) + 300f))
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"), tint = Forest) }
            Text(letter.title, color = Forest, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButton(onClick = { settings.updateTextSize(fontSize - 1f) }) {
                Text("A−", color = Muted, fontSize = 14.sp)
            }
            TextButton(onClick = { settings.updateTextSize(fontSize + 1f) }) {
                Text("A+", color = Muted, fontSize = 18.sp)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) tr("Retirer des favoris") else tr("Ajouter aux favoris"),
                    tint = if (isFavorite) Gold else Forest
                )
            }
        }
        HorizontalDivider(color = CardBorder)

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (letter.numbered) trn("LETTRE N°{0}", letter.number) else tr("COMPLÉMENTS"),
                color = Gold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp
            )
            Text(letter.title, color = Forest, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(
                letter.date.ifBlank { tr("Date non indiquée dans la source") },
                color = GoldDeep, fontWeight = FontWeight.Medium
            )

            if (settings.voiceEnabled) {
                val mine = speaker.isFor(letter.id)
                val st = if (mine) speaker.state else Speaker.State.IDLE
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { speaker.toggle(letter.id, listOf(letter.date, letter.body).filter { it.isNotBlank() }.joinToString("\n\n")) },
                        colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Gold),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(if (st == Speaker.State.SPEAKING) Icons.Default.Pause else Icons.Default.VolumeUp, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when (st) {
                                Speaker.State.SPEAKING -> if (speaker.loading && mine) tr("Préparation…") else tr("Pause")
                                Speaker.State.PAUSED -> tr("Reprendre")
                                Speaker.State.IDLE -> tr("Écouter la lettre")
                            }, color = Color.White
                        )
                    }
                    if (st == Speaker.State.IDLE) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            tr("Je te lis la lettre"),
                            color = GoldDeep, fontSize = 16.sp,
                            fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic
                        )
                    }
                    if (st != Speaker.State.IDLE) {
                        Spacer(Modifier.width(6.dp))
                        TextButton(onClick = { speaker.stop() }) {
                            Icon(Icons.Default.Stop, null, tint = Forest); Text(tr("Arrêter"), color = Forest)
                        }
                    }
                }
                if (mine && speaker.loading) Text(tr("Préparation de la voix Aurore…"), color = Muted, fontSize = 12.sp)
                if (mine) speaker.error?.let { Text(it, color = Color(0xFF9E3D32), fontSize = 12.sp) }
            }

            if (!Lang.isFrench) EnglishTranslationCard(letter.id, letter.body, fontSize)

            // Le texte français de koulam.app reste toujours de gauche à droite.
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
            ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                SelectionContainer {
                    Text(
                        shown,
                        Modifier.padding(18.dp).bringIntoViewRequester(requester),
                        onTextLayout = { layout = it },
                        color = Ink,
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.55f).sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
            }

            // Référence et source
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, GoldBrush)
            ) {
                Column(Modifier.fillMaxWidth().background(ForestBrush).padding(16.dp)) {
                    Text(tr("RÉFÉRENCE"), color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(letter.reference, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText(letter))
                            }
                            context.startActivity(Intent.createChooser(send, tr("Partager la lettre")))
                        }) {
                            Icon(Icons.Default.Share, null, tint = Gold)
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Partager"), color = Gold)
                        }
                    }
                    // Mention discrète de la source de la traduction
                    Text(
                        tr("Traduction : koulam.app"),
                        color = GoldLight.copy(alpha = .55f), fontSize = 11.sp,
                        modifier = Modifier.clickable { uri.openUri(letter.sourceUrl) }.padding(top = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Texte partagé : la lettre elle-même (numéro, date, texte intégral, référence).
 * Le lien seul ouvrait la page de koulam.app, qui contient plusieurs lettres :
 * l'ami voyait alors une autre lettre en premier.
 */
internal fun shareText(letter: com.iguerot.hakodech.data.Letter): String = buildString {
    append("✉️ ").append(letter.title)
    if (letter.date.isNotBlank()) append(" — ").append(letter.date)
    append("\n\n")
    append(letter.body.trim())
    append("\n\n📖 Référence : ").append(letter.reference)
    append("\nTraduction : koulam.app (page ").append(letter.page).append(")")
    append("\n").append(letter.sourceUrl)
    if (com.iguerot.hakodech.Config.PARTAGE_URL.isNotBlank()) {
        append("\n\nApplication Iguerot Hakodech : ").append(com.iguerot.hakodech.Config.PARTAGE_URL)
    }
}
