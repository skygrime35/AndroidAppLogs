package com.androidapplogs.domain.repository

import com.androidapplogs.domain.model.AppInfo
import com.androidapplogs.domain.model.LogEntry

interface LogRepository {
    fun getApps(searchQuery: String): List<AppInfo>
    fun getLogsForApp(packageName: String, limit: Int = 1000): List<LogEntry>
    fun insertLogs(logs: List<LogEntry>)
    fun purgeLogsOlderThan(timestamp: Long)
    fun clearAllLogs()
    fun getRetentionDays(): Int
    fun saveRetentionDays(days: Int)
    fun isMockModeEnabled(): Boolean
    fun setMockModeEnabled(enabled: Boolean)
}
