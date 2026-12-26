package com.iguerot.hakodech.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iguerot.hakodech.R
import com.iguerot.hakodech.Config
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.VolunteerActivism

const val OHEL_EMAIL = "ohel@ohelchabad.org"
const val OHEL_FORM_URL = "https://www.ohelchabad.org/templates/articlecco_cdo/aid/78453/jewish/Send-A-Letter-Online.htm"
const val OHEL_INFO_URL = "https://www.ohelchabad.org/templates/articlecco_cdo/aid/78446/jewish/How-to-Send-a-Letter.htm"

/**
 * Image de l'en-tête : si une photo « photo_ohel » (jpg/png/webp) a été placée dans
 * app/src/main/res/drawable-nodpi/, elle est utilisée ; sinon, l'illustration du Ohel fournie.
 */
@Composable
fun OhelImage(modifier: Modifier = Modifier, alignment: Alignment = Alignment.Center) {
    Image(
        painter = painterResource(R.drawable.photo_ohel),
        contentDescription = "Le Rabbi au Ohel",
        contentScale = ContentScale.Crop,
        alignment = alignment,
        modifier = modifier
    )
}

/** Bouton d'accès affiché en haut de l'écran Recherche. */
@Composable
fun OhelButton(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, GoldBrush)
    ) {
        Row(Modifier.background(ForestBrush).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OhelImage(
                Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)).border(BorderStroke(1.5.dp, GoldBrush), RoundedCornerShape(14.dp)),
                alignment = BiasAlignment(-0.3f, -0.5f)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tr("Demande de bénédiction"), color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 17.sp, fontFamily = FontFamily.Serif)
                Text(tr("Envoyer une lettre au Ohel du Rabbi"), color = GoldLight, fontSize = 13.sp)
            }
            Icon(Icons.Default.Email, null, tint = Gold)
        }
    }
}

private class Person(name: String = "", mother: String = "") {
    var name by mutableStateOf(name)
    var mother by mutableStateOf(mother)
}

@Composable
fun OhelScreen(onBack: () -> Unit, onDonate: () -> Unit = {}) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val prefs = remember { context.getSharedPreferences("ohel", Context.MODE_PRIVATE) }

    var signerName by remember { mutableStateOf(prefs.getString("signer_name", "") ?: "") }
    var signerMother by remember { mutableStateOf(prefs.getString("signer_mother", "") ?: "") }
    val people = remember { mutableStateListOf(Person()) }
    var request by remember { mutableStateOf("") }
    var resolution by remember { mutableStateOf("") }

    val canSend = signerName.isNotBlank() && signerMother.isNotBlank() && request.isNotBlank()

    fun buildLetter(): String = buildString {
        appendLine("ב\"ה")
        appendLine()
        val named = people.filter { it.name.isNotBlank() }
        if (named.isNotEmpty()) {
            appendLine("Demande de bénédiction pour :")
            named.forEach { p ->
                appendLine("- ${p.name.trim()}" + if (p.mother.isNotBlank()) " fils/fille de ${p.mother.trim()}" else "")
            }
            appendLine()
        }
        appendLine(request.trim())
        if (resolution.isNotBlank()) {
            appendLine()
            appendLine("Bonne résolution : ${resolution.trim()}")
        }
        appendLine()
        append("${signerName.trim()} fils/fille de ${signerMother.trim()}")
    }

    fun send() {
        prefs.edit().putString("signer_name", signerName.trim()).putString("signer_mother", signerMother.trim()).apply()
        val subject = "Lettre pour le Ohel – ${signerName.trim()} ben/bat ${signerMother.trim()}"
        val body = buildLetter()
        val mailto = Uri.parse("mailto:$OHEL_EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
        val intent = Intent(Intent.ACTION_SENDTO, mailto).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(OHEL_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            context.startActivity(Intent.createChooser(intent, tr("Envoyer la lettre au Ohel")))
        } catch (e: ActivityNotFoundException) {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText("Lettre pour le Ohel", body))
            Toast.makeText(context, "Aucune messagerie trouvée : lettre copiée. Envoyez-la à $OHEL_EMAIL", Toast.LENGTH_LONG).show()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Gold, unfocusedBorderColor = CardBorder,
        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
    )

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"), tint = Forest) }
            Text(tr("Lettre au Ohel"), color = Forest, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider(color = CardBorder)

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(18.dp))
                    .border(BorderStroke(2.dp, GoldBrush), RoundedCornerShape(18.dp))
            ) {
                OhelImage(Modifier.fillMaxSize(), alignment = BiasAlignment(0f, -0.4f))
            }
            Text(
                tr("Demande de bénédiction"),
                color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            Text(
                tr("Les lettres envoyées à Ohel Chabad Lubavitch sont déposées au Ohel du Rabbi peu après leur réception. " +
                    "Indique le nom et le nom de la mère de chaque personne (de préférence le nom juif). La lettre peut être écrite en n'importe quelle langue."),
                color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center
            )

            SectionTitle(tr("Pour qui ?"))
            people.forEachIndexed { i, p ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(p.name, { p.name = it }, Modifier.weight(1f), label = { Text(tr("Prénom")) }, singleLine = true, colors = fieldColors)
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(p.mother, { p.mother = it }, Modifier.weight(1f), label = { Text(tr("Nom de la mère")) }, singleLine = true, colors = fieldColors)
                    if (people.size > 1) IconButton(onClick = { people.removeAt(i) }) { Icon(Icons.Default.Close, tr("Retirer"), tint = Muted) }
                }
            }
            TextButton(onClick = { people.add(Person()) }) {
                Icon(Icons.Default.Add, null, tint = Forest); Spacer(Modifier.width(4.dp)); Text(tr("Ajouter une personne"), color = Forest)
            }
            Text(tr("Laisser vide si la demande concerne seulement le signataire."), color = Muted, fontSize = 12.sp)

            SectionTitle(tr("Ta demande"))
            OutlinedTextField(
                request, { request = it }, Modifier.fillMaxWidth(),
                placeholder = { Text(tr("Ex. une bénédiction pour la guérison, la Parnassa, la réussite…")) },
                minLines = 5, colors = fieldColors
            )
            OutlinedTextField(
                resolution, { resolution = it }, Modifier.fillMaxWidth(),
                label = { Text(tr("Bonne résolution / mitsva ajoutée (facultatif)")) },
                minLines = 2, colors = fieldColors
            )

            SectionTitle(tr("Signataire"))
            Row {
                OutlinedTextField(signerName, { signerName = it }, Modifier.weight(1f), label = { Text(tr("Ton prénom")) }, singleLine = true, colors = fieldColors)
                Spacer(Modifier.width(6.dp))
                OutlinedTextField(signerMother, { signerMother = it }, Modifier.weight(1f), label = { Text(tr("Nom de ta mère")) }, singleLine = true, colors = fieldColors)
            }

            // Tsedaka avant d'écrire au Rabbi : la boîte du 770
            Card(
                colors = CardDefaults.cardColors(containerColor = GoldLight),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Gold)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(tr("Tsedaka"), color = Forest, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        tr("Il est de coutume de donner la tsedaka avant d'écrire au Rabbi."),
                        color = Ink, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    // Mène à la boîte de tsedaka du 770, sur la page d'accueil
                    Button(
                        onClick = onDonate,
                        colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = GoldBright)
                    ) {
                        Icon(Icons.Default.VolunteerActivism, null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Faire un don au Ohel"))
                    }
                }
            }

            Button(
                onClick = ::send,
                enabled = canSend,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Color.White)
            ) {
                Icon(Icons.Default.Email, null, tint = Gold); Spacer(Modifier.width(8.dp))
                Text("Envoyer à $OHEL_EMAIL", fontSize = 15.sp)
            }
            if (!canSend) Text(tr("Remplis ta demande, ton prénom et le nom de ta mère."), color = Muted, fontSize = 12.sp)
            Text(
                "Ta messagerie s'ouvre avec la lettre prête : vérifie-la puis appuie sur Envoyer.",
                color = Muted, fontSize = 12.sp
            )

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.padding(14.dp)) {
                    Text(tr("Autres moyens d'envoi"), color = Forest, fontWeight = FontWeight.SemiBold)
                    Text("Fax : +1 (718) 723-4444", color = Ink, fontSize = 13.sp)
                    Text("Courrier : 226-20 Francis Lewis Blvd, Cambria Heights, NY 11411, USA", color = Ink, fontSize = 13.sp)
                    TextButton(onClick = { uri.openUri(OHEL_FORM_URL) }) { Text(tr("Formulaire en ligne Ohel Chabad"), color = GoldDeep) }
                    TextButton(onClick = { uri.openUri(OHEL_INFO_URL) }) { Text(tr("Comment écrire une lettre (ohelchabad.org)"), color = GoldDeep) }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionTitle(t: String) {
    Text(t.uppercase(), color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
}
