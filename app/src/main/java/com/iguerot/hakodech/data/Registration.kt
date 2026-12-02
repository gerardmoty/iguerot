package com.iguerot.hakodech.data

import com.iguerot.hakodech.BuildConfig
import com.iguerot.hakodech.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Transmet prénom + e-mail à la liste des inscrits (Google Sheets via Apps Script). */
object Registration {

    /** Renvoie true si l'inscription a été transmise. */
    suspend fun sendIfPending(settings: Settings): Boolean = withContext(Dispatchers.IO) {
        if (!settings.registered || !settings.registrationPending) return@withContext true
        if (Config.INSCRIPTION_URL.isBlank()) return@withContext false
        try {
            fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
            val body = "prenom=${enc(settings.firstName)}&email=${enc(settings.email)}" +
                "&consentement=${if (settings.newsConsent) "oui" else "non"}" +
                "&version=${enc(BuildConfig.VERSION_NAME)}"
            val conn = (URL(Config.INSCRIPTION_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8")
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            conn.disconnect()
            val ok = code in 200..399
            if (ok) settings.markRegistrationSent()
            ok
        } catch (e: Exception) {
            false
        }
    }
}
