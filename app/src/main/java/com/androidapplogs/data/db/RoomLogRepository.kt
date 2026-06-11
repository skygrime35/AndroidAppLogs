package com.androidapplogs.data.db

import android.content.SharedPreferences
import com.androidapplogs.domain.model.AppInfo
import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.repository.LogRepository

class RoomLogRepository(
    private val logDao: LogDao,
    private val sharedPrefs: SharedPreferences
) : LogRepository {

    override fun getApps(searchQuery: String): List<AppInfo> {
        return logDao.getApps(searchQuery).map { it.toDomain() }
    }

    override fun getLogsForApp(packageName: String, limit: Int): List<LogEntry> {
        // Since we order by timestamp DESC in the DB query, we return them in that order.
        return logDao.getLogsForApp(packageName, limit).map { it.toDomain() }
    }

    override fun insertLogs(logs: List<LogEntry>) {
        logDao.insertLogs(logs.map { LogEntryEntity.fromDomain(it) })
    }

    override fun purgeLogsOlderThan(timestamp: Long) {
        logDao.purgeLogsOlderThan(timestamp)
    }

    override fun clearAllLogs() {
        logDao.clearAllLogs()
    }

    override fun getRetentionDays(): Int {
        return sharedPrefs.getInt("retention_days", 30)
    }

    override fun saveRetentionDays(days: Int) {
        sharedPrefs.edit().putInt("retention_days", days).apply()
    }

    override fun isMockModeEnabled(): Boolean {
        return sharedPrefs.getBoolean("mock_mode", true)
    }

    override fun setMockModeEnabled(enabled: Boolean) {
        sharedPrefs.edit().putBoolean("mock_mode", enabled).apply()
    }
}
