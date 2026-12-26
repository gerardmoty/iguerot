package com.iguerot.hakodech.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Réglages et profil de l'utilisateur, enregistrés sur le téléphone. */
class Settings(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var registered by mutableStateOf(p.getBoolean("registered", false)); private set
    var firstName by mutableStateOf(p.getString("first_name", "") ?: ""); private set
    var email by mutableStateOf(p.getString("email", "") ?: ""); private set
    var newsConsent by mutableStateOf(p.getBoolean("news_consent", false)); private set

    var voiceEnabled by mutableStateOf(p.getBoolean("voice", true)); private set
    var useAurore by mutableStateOf(p.getBoolean("aurore", true)); private set
    var textSize by mutableFloatStateOf(p.getFloat("text_size", 17f)); private set
    var alertsEnabled by mutableStateOf(p.getBoolean("alerts", true)); private set

    /** Inscription pas encore transmise (pas de connexion ou adresse non configurée). */
    val registrationPending get() = p.getBoolean("registration_pending", false)

    /** Plus grand numéro de lettre connu, pour détecter les nouvelles publications. */
    var knownMaxLetter: Int
        get() = p.getInt("known_max_letter", 0)
        set(v) { p.edit().putInt("known_max_letter", v).apply() }
    var knownPageCount: Int
        get() = p.getInt("known_page_count", 0)
        set(v) { p.edit().putInt("known_page_count", v).apply() }
    var newLettersBanner: Int
        get() = p.getInt("new_letters_banner", 0)
        set(v) { p.edit().putInt("new_letters_banner", v).apply() }

    fun saveProfile(name: String, mail: String, consent: Boolean) {
        firstName = name.trim(); email = mail.trim(); newsConsent = consent; registered = true
        p.edit().putBoolean("registered", true).putString("first_name", firstName)
            .putString("email", email).putBoolean("news_consent", consent)
            .putBoolean("registration_pending", true).apply()
    }

    fun markRegistrationSent() { p.edit().putBoolean("registration_pending", false).apply() }

    fun updateAurore(v: Boolean) { useAurore = v; p.edit().putBoolean("aurore", v).apply() }
    fun updateVoice(v: Boolean) { voiceEnabled = v; p.edit().putBoolean("voice", v).apply() }
    fun updateTextSize(v: Float) { textSize = v.coerceIn(13f, 28f); p.edit().putFloat("text_size", textSize).apply() }
    fun updateAlerts(v: Boolean) { alertsEnabled = v; p.edit().putBoolean("alerts", v).apply() }

    companion object {
        private val EMAIL = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]{2,}$""")
        fun isValidEmail(s: String) = EMAIL.matches(s.trim())
    }
}
