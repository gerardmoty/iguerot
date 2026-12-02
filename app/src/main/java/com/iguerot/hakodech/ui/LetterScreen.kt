package com.iguerot.hakodech.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun LetterScreen(
    letter: Letter,
    highlightTerms: List<String>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    settings: Settings,
    speaker: Speaker,
) {
    val uri = LocalUriHandler.current
    val context = LocalContext.current
    val fontSize = settings.textSize
    val body = remember(letter.id, highlightTerms) { highlightedTerms(letter.body, highlightTerms) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Forest) }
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
                    contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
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
                if (letter.numbered) "LETTRE N°${letter.number}" else "COMPLÉMENTS",
                color = Gold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp
            )
            Text(letter.title, color = Forest, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(
                letter.date.ifBlank { "Date non indiquée dans la source" },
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
                                Speaker.State.SPEAKING -> "Pause"
                                Speaker.State.PAUSED -> "Reprendre"
                                Speaker.State.IDLE -> "Écouter la lettre"
                            }, color = Color.White
                        )
                    }
                    if (st != Speaker.State.IDLE) {
                        Spacer(Modifier.width(6.dp))
                        TextButton(onClick = { speaker.stop() }) {
                            Icon(Icons.Default.Stop, null, tint = Forest); Text("Arrêter", color = Forest)
                        }
                    }
                }
                speaker.error?.let { Text(it, color = Color(0xFF9E3D32), fontSize = 12.sp) }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                SelectionContainer {
                    Text(
                        body,
                        Modifier.padding(18.dp),
                        color = Ink,
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.55f).sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            // Référence et source
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, GoldBrush)
            ) {
                Column(Modifier.fillMaxWidth().background(ForestBrush).padding(16.dp)) {
                    Text("RÉFÉRENCE", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(letter.reference, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text("Source : traduction française publiée par Koulam", color = GoldLight, fontSize = 13.sp)
                    Text(letter.sourceUrl, color = GoldLight, fontSize = 13.sp)
                    val fetched = remember(letter.fetchedAt) {
                        DateFormat.getDateInstance(DateFormat.LONG, Locale.FRANCE).format(Date(letter.fetchedAt))
                    }
                    Text("Texte repris tel quel de la source, le $fetched.", color = GoldLight.copy(alpha = .8f), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row {
                        TextButton(onClick = { uri.openUri(letter.sourceUrl) }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = Gold)
                            Spacer(Modifier.width(6.dp))
                            Text("Vérifier sur koulam.app", color = Gold)
                        }
                        TextButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${letter.reference}\n${letter.date}\n${letter.sourceUrl}")
                            }
                            context.startActivity(Intent.createChooser(send, "Partager la référence"))
                        }) {
                            Icon(Icons.Default.Share, null, tint = Gold)
                            Spacer(Modifier.width(6.dp))
                            Text("Partager", color = Gold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
