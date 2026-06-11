package com.androidapplogs.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.androidapplogs.domain.model.LogEntry

@Entity(tableName = "log_entries")
data class LogEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long? = null,
    val packageName: String,
    val appName: String,
    val timestamp: Long,
    val level: String,
    val tag: String,
    val message: String
) {
    fun toDomain(): LogEntry = LogEntry(
        id = id,
        packageName = packageName,
        appName = appName,
        timestamp = timestamp,
        level = level,
        tag = tag,
        message = message
    )

    companion object {
        fun fromDomain(domain: LogEntry): LogEntryEntity = LogEntryEntity(
            id = domain.id,
            packageName = domain.packageName,
            appName = domain.appName,
            timestamp = domain.timestamp,
            level = domain.level,
            tag = domain.tag,
            message = domain.message
        )
    }
}
