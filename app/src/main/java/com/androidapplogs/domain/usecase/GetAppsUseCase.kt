package com.androidapplogs.domain.usecase

import com.androidapplogs.domain.model.AppInfo
import com.androidapplogs.domain.repository.LogRepository

class GetAppsUseCase(private val repository: LogRepository) {
    operator fun invoke(searchQuery: String): List<AppInfo> {
        return repository.getApps(searchQuery)
    }
}
