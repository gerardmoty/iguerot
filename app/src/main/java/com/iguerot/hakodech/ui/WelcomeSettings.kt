package com.iguerot.hakodech.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iguerot.hakodech.BuildConfig
import com.iguerot.hakodech.Config
import com.iguerot.hakodech.data.Settings

@Composable
private fun goldFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold, unfocusedBorderColor = CardBorder,
    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
)

/** Lanceur de la demande d'autorisation des notifications (Android 13+). */
@Composable
fun rememberNotificationPermission(): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    return { if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
}

// ---------------------------------------------------------------- Accueil / inscription

@Composable
fun WelcomeScreen(onDone: (name: String, email: String, consent: Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    var tried by remember { mutableStateOf(false) }
    val askNotif = rememberNotificationPermission()
    val emailOk = Settings.isValidEmail(email)
    val ok = name.isNotBlank() && emailOk

    Box(Modifier.fillMaxSize().background(ForestBrush).safeDrawingPadding()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("בס״ד", color = Gold, fontSize = 14.sp, modifier = Modifier.align(Alignment.End))
            Spacer(Modifier.height(10.dp))
            Text("אגרות קודש", color = GoldBright, fontSize = 38.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Box(Modifier.width(120.dp).height(2.dp).background(GoldBrush))
            Text("IGUEROT HAKODECH", color = Color.White, fontSize = 15.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
            Text(
                tr("Les lettres du Rabbi de Loubavitch en français"),
                color = GoldLight, fontFamily = FontFamily.Serif, fontSize = 17.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Cream), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Bienvenue"), color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        TextButton(onClick = { Lang.toggle(ctx) }) {
                            Text(if (Lang.english) "🇫🇷 Français" else "🇬🇧 English", color = GoldDeep, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(tr("Pour entrer dans l'application, indique ton prénom et ton adresse e-mail."), color = Muted, fontSize = 14.sp)
                    OutlinedTextField(
                        name, { name = it }, Modifier.fillMaxWidth(),
                        label = { Text(tr("Prénom")) }, singleLine = true, colors = goldFieldColors(),
                        isError = tried && name.isBlank()
                    )
                    OutlinedTextField(
                        email, { email = it.trim() }, Modifier.fillMaxWidth(),
                        label = { Text(tr("Adresse e-mail")) }, singleLine = true, colors = goldFieldColors(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = tried && !emailOk,
                        supportingText = { if (tried && !emailOk) Text(tr("Adresse e-mail invalide")) }
                    )
                    Row(
                        Modifier.fillMaxWidth().clickable { consent = !consent },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(consent, { consent = it }, colors = CheckboxDefaults.colors(checkedColor = Forest))
                        Text("Je souhaite être prévenu(e) par e-mail des nouvelles lettres et des mises à jour.", color = Ink, fontSize = 14.sp)
                    }
                    Button(
                        onClick = {
                            tried = true
                            if (ok) { askNotif(); onDone(name, email, consent) }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = GoldBright),
                        border = BorderStroke(1.5.dp, GoldBrush),
                        shape = RoundedCornerShape(26.dp)
                    ) { Text(tr("Entrer"), fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif) }
                    Text(
                        tr("Ton prénom et ton e-mail sont transmis à l'éditeur de l'application, uniquement pour " +
                            "te tenir informé(e) si tu as coché la case. Ils ne sont ni vendus ni partagés. " +
                            "Tu peux demander leur suppression à tout moment (bouton WhatsApp dans les réglages)."),
                        color = Muted, fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Réglages

@Composable
fun SettingsScreen(settings: Settings, onAlertsChanged: (Boolean) -> Unit, onEditProfile: (String, String, Boolean) -> Unit, onBack: () -> Unit, voice: VoicePlayer? = null) {
    val context = LocalContext.current
    val askNotif = rememberNotificationPermission()
    var name by remember { mutableStateOf(settings.firstName) }
    var email by remember { mutableStateOf(settings.email) }
    var consent by remember { mutableStateOf(settings.newsConsent) }
    val changed = name.trim() != settings.firstName || email.trim() != settings.email || consent != settings.newsConsent

    fun whatsapp(number: String) {
        val msg = Uri.encode("Bonjour, je vous écris depuis l'application Iguerot Hakodech.")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number?text=$msg")))
        } catch (e: Exception) { }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"), tint = Forest) }
            Text(tr("Réglages"), color = Forest, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider(color = CardBorder)

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsCard(tr("Lecture")) {
                SwitchRow(tr("Bouton « Écouter la lettre »"), tr("Lecture des lettres à voix haute."), settings.voiceEnabled) {
                    settings.updateVoice(it)
                }
                if (settings.voiceEnabled) SwitchRow(
                    tr("Voix Aurore"),
                    "Voix française naturelle (Internet la première fois, puis gardée sur le téléphone). Désactivée : voix du téléphone.",
                    settings.useAurore
                ) { settings.updateAurore(it) }
                if (settings.voiceEnabled && voice != null) {
                    OutlinedButton(
                        onClick = { voice.runTest() },
                        enabled = !voice.testing,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Gold)
                    ) { Text(if (voice.testing) tr("Essai en cours…") else tr("Tester la voix Aurore"), color = Forest) }
                    voice.testResult?.let {
                        Text(it, color = if (it.startsWith("✓")) Forest else Color(0xFF9E3D32), fontSize = 13.sp)
                    }
                }
                Text(tr("Taille du texte des lettres : ${settings.textSize.toInt()}", "Letter text size: ${settings.textSize.toInt()}"), color = Ink, fontSize = 14.sp)
                Slider(
                    value = settings.textSize, onValueChange = { settings.updateTextSize(it) },
                    valueRange = 13f..28f, steps = 14,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Forest)
                )
                Text(
                    tr("Ceci est un exemple de texte à cette taille."),
                    color = Ink, fontSize = settings.textSize.sp, fontFamily = FontFamily.Serif
                )
            }

            SettingsCard(tr("Alertes")) {
                SwitchRow(tr("Nouvelles lettres"), tr("Être prévenu(e) quand de nouvelles lettres sont publiées."), settings.alertsEnabled) {
                    settings.updateAlerts(it)
                    if (it) askNotif()
                    onAlertsChanged(it)
                }
            }

            SettingsCard(tr("Mon profil")) {
                OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text(tr("Prénom")) }, singleLine = true, colors = goldFieldColors())
                OutlinedTextField(
                    email, { email = it.trim() }, Modifier.fillMaxWidth(), label = { Text(tr("Adresse e-mail")) }, singleLine = true,
                    colors = goldFieldColors(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = !Settings.isValidEmail(email)
                )
                Row(Modifier.fillMaxWidth().clickable { consent = !consent }, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(consent, { consent = it }, colors = CheckboxDefaults.colors(checkedColor = Forest))
                    Text(tr("Recevoir les nouvelles par e-mail"), color = Ink, fontSize = 14.sp)
                }
                if (changed) Button(
                    onClick = { onEditProfile(name, email, consent) },
                    enabled = name.isNotBlank() && Settings.isValidEmail(email),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Color.White)
                ) { Text(tr("Enregistrer")) }
            }

            SettingsCard(tr("Nous contacter")) {
                val numbers = listOf("WhatsApp France" to Config.WHATSAPP_FRANCE, "WhatsApp Israël" to Config.WHATSAPP_ISRAEL)
                    .filter { it.second.isNotBlank() }
                if (numbers.isEmpty()) {
                    Text(tr("Les numéros WhatsApp seront ajoutés prochainement."), color = Muted, fontSize = 13.sp)
                }
                numbers.forEach { (label, number) ->
                    OutlinedButton(
                        onClick = { whatsapp(number) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color(0xFF25D366))
                    ) {
                        Icon(Icons.Default.Chat, null, tint = Color(0xFF25D366))
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = Forest)
                    }
                }
            }

            SettingsCard(tr("Partager")) {
                Button(
                    onClick = {
                        val msg = "Découvre l'application Iguerot Hakodech : les lettres du Rabbi en français, " +
                            "la roue des 12 tribus et la demande de bénédiction au Ohel." +
                            (if (Config.PARTAGE_URL.isNotBlank()) "\n\nTéléchargement : ${Config.PARTAGE_URL}" else "")
                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, msg) }
                        context.startActivity(Intent.createChooser(send, tr("Partager l'application")))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = GoldBright)
                ) { Text(tr("Partager l'application")) }
                if (Config.PARTAGE_URL.isBlank()) Text(tr("Le lien de téléchargement sera ajouté prochainement."), color = Muted, fontSize = 12.sp)
            }

            SettingsCard(tr("À propos")) {
                Text("Iguerot Hakodech — version ${BuildConfig.VERSION_NAME}", color = Ink, fontSize = 14.sp)
                Text(tr("Les lettres du Rabbi de Loubavitch en français."), color = Muted, fontSize = 13.sp)
                Text(tr("Traductions : koulam.app"), color = Muted.copy(alpha = .7f), fontSize = 11.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title.uppercase(), color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Forest, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Switch(
            checked, onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Gold, checkedTrackColor = Forest)
        )
    }
}
