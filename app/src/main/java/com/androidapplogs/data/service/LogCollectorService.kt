package com.androidapplogs.data.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.androidapplogs.data.db.AppDatabase
import com.androidapplogs.data.db.RoomLogRepository
import com.androidapplogs.domain.usecase.PurgeOldLogsUseCase
import com.androidapplogs.presentation.MainActivity
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

class LogCollectorService : Service() {

    private var logcatReader: LogcatReader? = null
    private var scheduler: ScheduledExecutorService? = null
    private lateinit var repository: RoomLogRepository
    private lateinit var purgeUseCase: PurgeOldLogsUseCase

    companion object {
        const val CHANNEL_ID = "log_collector_channel"
        const val NOTIFICATION_ID = 1
        private var isServiceRunning = false

        fun isRunning() = isServiceRunning
    }

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true

        val db = androidx.room.Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "android_app_logs.db"
        ).allowMainThreadQueries().build()

        val sharedPrefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        repository = RoomLogRepository(db.logDao(), sharedPrefs)
        purgeUseCase = PurgeOldLogsUseCase(repository)

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        stopLogging()
        startLogging()
        return START_STICKY
    }

    private fun startLogging() {
        scheduler = Executors.newSingleThreadScheduledExecutor()

        scheduler?.scheduleAtFixedRate({
            try {
                purgeUseCase()
            } catch (e: Exception) {
                // Ignore
            }
        }, 0, 12, TimeUnit.HOURS)

        if (repository.isMockModeEnabled()) {
            scheduler?.scheduleAtFixedRate({
                try {
                    val log = MockLogGenerator.generateSingleLog()
                    repository.insertLogs(listOf(log))
                } catch (e: Exception) {
                    // Ignore
                }
            }, 0, 2000, TimeUnit.MILLISECONDS)
        } else {
            logcatReader = LogcatReader(applicationContext, repository)
            logcatReader?.start()
        }
    }

    private fun stopLogging() {
        logcatReader?.stop()
        logcatReader = null
        scheduler?.shutdownNow()
        scheduler = null
    }

    override fun onDestroy() {
        stopLogging()
        isServiceRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Log Collector Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, flags
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AndroidAppLogs")
            .setContentText("Collecting system logs...")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentIntent(pendingIntent)
            .build()
    }
}
