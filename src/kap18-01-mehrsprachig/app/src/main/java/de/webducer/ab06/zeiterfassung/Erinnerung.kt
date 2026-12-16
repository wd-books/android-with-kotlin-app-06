package de.webducer.ab06.zeiterfassung

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

private const val KANAL = "erinnerung"
private const val AUFTRAG = "erinnerung"
private const val MELDUNG = 1

/** Erinnert daran, eine lange laufende Erfassung zu stoppen. */
object Erinnerung {
    fun kanalAnlegen(context: Context) {
        val kanal = NotificationChannelCompat
            .Builder(                                                       // <1>
                KANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT
            )
            .setName(context.getString(R.string.kanal_name))
            .setDescription(context.getString(R.string.kanal_beschreibung))
            .build()
        NotificationManagerCompat.from(context)
            .createNotificationChannel(kanal)
    }

    fun planen(context: Context) {
        val auftrag = OneTimeWorkRequestBuilder<ErinnerungsWorker>()        // <2>
            .setInitialDelay(4, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(                                               // <3>
                AUFTRAG, ExistingWorkPolicy.REPLACE, auftrag
            )
    }

    fun streichen(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(AUFTRAG)
        NotificationManagerCompat.from(context).cancel(MELDUNG)             // <4>
    }
}

/** Läuft im Hintergrund, auch wenn die App längst beendet ist. */
class ErinnerungsWorker(
    context: Context,
    parameter: WorkerParameters
) : CoroutineWorker(context, parameter) {                                   // <5>
    override suspend fun doWork(): Result {
        val app = applicationContext as ZeiterfassungApplication
        val laufend = app.erfassungsspeicher.laufend.first()                // <6>
            ?: return Result.success()

        val erlaubt =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(                          // <7>
                    app, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        if (!erlaubt) return Result.success()

        val meldung = NotificationCompat.Builder(app, KANAL)                // <8>
            .setSmallIcon(R.drawable.baseline_timer_24)
            .setContentTitle(
                app.getString(R.string.erinnerung_titel, laufend.taetigkeit)
            )
            .setContentText(
                app.getString(R.string.erinnerung_text, laufend.seit.alsUhrzeit(app))
            )
            .build()
        NotificationManagerCompat.from(app).notify(MELDUNG, meldung)
        return Result.success()
    }
}
