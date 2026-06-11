package com.androidapplogs.domain.usecase

import com.androidapplogs.domain.repository.LogRepository

class SettingsUseCase(private val repository: LogRepository) {
    fun getRetentionDays(): Int {
        return repository.getRetentionDays()
    }

    fun saveRetentionDays(days: Int) {
        repository.saveRetentionDays(days)
    }

    fun isMockModeEnabled(): Boolean {
        return repository.isMockModeEnabled()
    }

    fun setMockModeEnabled(enabled: Boolean) {
        repository.setMockModeEnabled(enabled)
    }

    fun clearAllLogs() {
        repository.clearAllLogs()
    }
}
