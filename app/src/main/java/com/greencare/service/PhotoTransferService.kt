package com.greencare.service

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.greencare.GreenCareApplication
import com.greencare.MainActivity
import com.greencare.R
import com.greencare.util.NotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * Contrainte technique #6 : Service Android en premier plan pour transférer la photo
 * vers l'outil d'identification avec une notification de progression.
 */
class PhotoTransferService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val photoPath = intent?.getStringExtra(EXTRA_PHOTO_PATH).orEmpty()
        val organ = intent?.getStringExtra(EXTRA_ORGAN).orEmpty().ifBlank { "Feuille" }

        NotificationHelper.ensureChannels(this)
        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            FOREGROUND_NOTIFICATION_ID,
            buildProgressNotification(10, "Préparation de la photo..."),
            fgType
        )

        if (photoPath.isBlank()) {
            PhotoTransferProgressBus.onFailed("Chemin de photographie manquant.")
            stopForegroundAndFinish()
            return START_NOT_STICKY
        }

        serviceScope.launch {
            try {
                updateStage(25, "Préparation de la photo...")
                delay(250)

                updateStage(55, "Envoi vers l'analyse botanique...")
                val app = application as GreenCareApplication
                val result = app.botanicalRepository.identifyPlantFromPhoto(File(photoPath), organ)

                updateStage(90, "Analyse terminée...")
                delay(200)

                PhotoTransferProgressBus.onCompleted(result)
                result.candidates.firstOrNull()?.let { top ->
                    postCompletionNotification(top.commonName, top.scoreLabel)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                PhotoTransferProgressBus.onFailed("Impossible d'analyser la photo.")
            } finally {
                stopForegroundAndFinish()
            }
        }

        return START_NOT_STICKY
    }

    private fun updateStage(progress: Int, message: String) {
        PhotoTransferProgressBus.onProgress(progress, message)
        if (!NotificationHelper.hasNotificationPermission(this)) return
        try {
            NotificationManagerCompat.from(this)
                .notify(FOREGROUND_NOTIFICATION_ID, buildProgressNotification(progress, message))
        } catch (_: SecurityException) {
            // Permission notifications retirée pendant le transfert
        }
    }

    private fun buildProgressNotification(progress: Int, stageText: String) =
        NotificationCompat.Builder(this, NotificationHelper.CHANNEL_TRANSFER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("GreenCare • Identification")
            .setContentText(stageText)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(createLaunchPendingIntent())
            .build()

    private fun postCompletionNotification(topMatch: String, confidence: String) {
        if (!NotificationHelper.hasNotificationPermission(this)) return
        val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_TRANSFER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Identification terminée")
            .setContentText("Proposition principale : $topMatch ($confidence)")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(createLaunchPendingIntent())
            .build()
        try {
            NotificationManagerCompat.from(this).notify(COMPLETION_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission notifications retirée pendant le transfert
        }
    }

    private fun createLaunchPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this, 901, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun stopForegroundAndFinish() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_PHOTO_PATH = "extra_photo_path"
        private const val EXTRA_ORGAN = "extra_organ"
        private const val FOREGROUND_NOTIFICATION_ID = 4101
        private const val COMPLETION_NOTIFICATION_ID = 4102

        fun startTransfer(context: Context, photoPath: String, organ: String) {
            val intent = Intent(context, PhotoTransferService::class.java).apply {
                putExtra(EXTRA_PHOTO_PATH, photoPath)
                putExtra(EXTRA_ORGAN, organ)
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
