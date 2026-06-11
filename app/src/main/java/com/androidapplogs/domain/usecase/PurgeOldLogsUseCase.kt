package com.androidapplogs.domain.usecase

import com.androidapplogs.domain.repository.LogRepository

class PurgeOldLogsUseCase(private val repository: LogRepository) {
    operator fun invoke() {
        val days = repository.getRetentionDays()
        val retentionMillis = days.toLong() * 24L * 60L * 60L * 1000L
        val cutoff = System.currentTimeMillis() - retentionMillis
        repository.purgeLogsOlderThan(cutoff)
    }
}
