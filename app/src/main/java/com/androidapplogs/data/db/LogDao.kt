package com.androidapplogs.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LogDao {
    @Query("""
        SELECT packageName, appName, COUNT(*) as logCount, MAX(timestamp) as latestLogTimestamp 
        FROM log_entries 
        WHERE (:query = '' OR packageName LIKE '%' || :query || '%' OR appName LIKE '%' || :query || '%')
        GROUP BY packageName, appName
    """)
    fun getApps(query: String): List<AppInfoTuple>

    @Query("SELECT * FROM log_entries WHERE packageName = :packageName ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsForApp(packageName: String, limit: Int): List<LogEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertLogs(logs: List<LogEntryEntity>)

    @Query("DELETE FROM log_entries WHERE timestamp < :timestamp")
    fun purgeLogsOlderThan(timestamp: Long)

    @Query("DELETE FROM log_entries")
    fun clearAllLogs()
}
