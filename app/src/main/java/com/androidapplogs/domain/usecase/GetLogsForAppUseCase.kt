package com.androidapplogs.domain.usecase

import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.repository.LogRepository

class GetLogsForAppUseCase(private val repository: LogRepository) {
    operator fun invoke(packageName: String, limit: Int = 1000): List<LogEntry> {
        return repository.getLogsForApp(packageName, limit)
    }
}
