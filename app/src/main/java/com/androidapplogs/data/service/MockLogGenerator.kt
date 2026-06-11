package com.androidapplogs.data.service

import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.repository.LogRepository
import kotlin.random.Random

object MockLogGenerator {
    private val APPS = listOf(
        Pair("com.android.systemui", "System UI"),
        Pair("com.google.android.youtube", "YouTube"),
        Pair("com.whatsapp", "WhatsApp"),
        Pair("com.android.chrome", "Chrome"),
        Pair("com.spotify.music", "Spotify"),
        Pair("com.google.android.gms", "Google Play Services")
    )

    private val LOG_LEVELS = listOf("V", "D", "I", "W", "E")

    private val TAGS = listOf(
        "ActivityManager", "WindowManager", "NotificationService",
        "VideoPlayer", "NetworkFetcher", "DatabaseHelper",
        "AuthHandler", "AudioService", "BlinkEngine", "ChatSession"
    )

    private val MESSAGES = listOf(
        "Starting activity: Intent { act=android.intent.action.MAIN }",
        "Failed to fetch resource from server: TimeoutException",
        "User logged in successfully: session_token=abc123xyz",
        "Rendering frame took too long: 45ms (threshold is 16ms)",
        "Connection established with WebSocket server",
        "Saving user preference: theme=dark_mode",
        "Database upgraded to version 4",
        "Received push notification: message_id=98765",
        "Low memory warning! Purging cache.",
        "Buffer underrun in audio track player",
        "Page loaded successfully: https://google.com",
        "Background sync started for account: primary"
    )

    fun generateInitialLogs(repository: LogRepository, count: Int = 100) {
        val now = System.currentTimeMillis()
        val logs = List(count) {
            val app = APPS[Random.nextInt(APPS.size)]
            val level = LOG_LEVELS[Random.nextInt(LOG_LEVELS.size)]
            val tag = TAGS[Random.nextInt(TAGS.size)]
            val msg = MESSAGES[Random.nextInt(MESSAGES.size)]
            // Distribute logs over the last 30 days
            val timestamp = now - Random.nextLong(30L * 24L * 60L * 60L * 1000L)
            LogEntry(
                packageName = app.first,
                appName = app.second,
                timestamp = timestamp,
                level = level,
                tag = tag,
                message = msg
            )
        }
        repository.insertLogs(logs)
    }

    fun generateSingleLog(): LogEntry {
        val app = APPS[Random.nextInt(APPS.size)]
        val level = LOG_LEVELS[Random.nextInt(LOG_LEVELS.size)]
        val tag = TAGS[Random.nextInt(TAGS.size)]
        val msg = MESSAGES[Random.nextInt(MESSAGES.size)]
        return LogEntry(
            packageName = app.first,
            appName = app.second,
            timestamp = System.currentTimeMillis(),
            level = level,
            tag = tag,
            message = msg
        )
    }
}
