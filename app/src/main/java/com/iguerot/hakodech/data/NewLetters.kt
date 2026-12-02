package com.iguerot.hakodech.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.iguerot.hakodech.MainActivity
import com.iguerot.hakodech.R
import java.util.concurrent.TimeUnit

/** Détection des nouvelles lettres publiées sur koulam.app. */
object NewLetters {
    private const val CHANNEL = "nouvelles_lettres"
    private const val WORK = "verif_nouvelles_lettres"

    /** Compare le sommaire actuel avec ce qui était connu. Renvoie le nombre de nouvelles lettres (0 si rien). */
    suspend fun check(context: Context): Int {
        val repo = LetterRepository(context)
        val settings = Settings(context)
        val index = repo.pageIndex(forceRefresh = true)
        val maxLetter = index.mapNotNull { it.last }.maxOrNull() ?: return 0
        val pages = index.size
        val knownMax = settings.knownMaxLetter
        val knownPages = settings.knownPageCount
        settings.knownMaxLetter = maxOf(maxLetter, knownMax)
        settings.knownPageCount = maxOf(pages, knownPages)
        if (knownMax == 0) return 0 // premier passage : on mémorise seulement
        val added = (maxLetter - knownMax).coerceAtLeast(0)
        val result = if (added > 0) added else if (pages > knownPages) pages - knownPages else 0
        if (result > 0) settings.newLettersBanner = settings.newLettersBanner + result
        return result
    }

    fun schedule(context: Context, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) { wm.cancelUniqueWork(WORK); return }
        val req = PeriodicWorkRequestBuilder<NewLettersWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        wm.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun notify(context: Context, count: Int) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Nouvelles lettres", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = if (count == 1) "Une nouvelle lettre du Rabbi est disponible." else "$count nouvelles lettres du Rabbi sont disponibles."
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Iguerot Hakodech")
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(context).notify(1001, n) } catch (e: SecurityException) { }
    }
}

class NewLettersWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result = try {
        val n = NewLetters.check(applicationContext)
        if (n > 0) NewLetters.notify(applicationContext, n)
        Registration.sendIfPending(Settings(applicationContext))
        Result.success()
    } catch (e: SourceException) {
        Result.retry()
    }
}
