package com.androidapplogs.presentation

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.androidapplogs.data.db.AppDatabase
import com.androidapplogs.data.db.RoomLogRepository
import com.androidapplogs.data.service.LogCollectorService
import com.androidapplogs.data.service.MockLogGenerator
import com.androidapplogs.domain.model.AppInfo
import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.usecase.GetAppsUseCase
import com.androidapplogs.domain.usecase.GetLogsForAppUseCase
import com.androidapplogs.domain.usecase.SettingsUseCase

class AppLogsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RoomLogRepository
    private val getAppsUseCase: GetAppsUseCase
    private val getLogsUseCase: GetLogsForAppUseCase
    private val settingsUseCase: SettingsUseCase

    private val _apps = MutableLiveData<List<AppInfo>>()
    val apps: LiveData<List<AppInfo>> = _apps

    private val _logs = MutableLiveData<List<LogEntry>>()
    val logs: LiveData<List<LogEntry>> = _logs

    private val _retentionDays = MutableLiveData<Int>()
    val retentionDays: LiveData<Int> = _retentionDays

    private val _mockMode = MutableLiveData<Boolean>()
    val mockMode: LiveData<Boolean> = _mockMode

    init {
        val db = androidx.room.Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "android_app_logs.db"
        ).allowMainThreadQueries().build()

        val sharedPrefs = application.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        repository = RoomLogRepository(db.logDao(), sharedPrefs)
        getAppsUseCase = GetAppsUseCase(repository)
        getLogsUseCase = GetLogsForAppUseCase(repository)
        settingsUseCase = SettingsUseCase(repository)

        _retentionDays.value = settingsUseCase.getRetentionDays()
        _mockMode.value = settingsUseCase.isMockModeEnabled()

        if (settingsUseCase.isMockModeEnabled()) {
            val appsList = getAppsUseCase("")
            if (appsList.isEmpty()) {
                MockLogGenerator.generateInitialLogs(repository, 200)
            }
        }

        startCollectorService()
    }

    fun loadApps(query: String) {
        val list = getAppsUseCase(query)
        _apps.value = list.sortedBy { it.appName.lowercase() }
    }

    fun loadLogs(packageName: String) {
        _logs.value = getLogsUseCase(packageName)
    }

    fun saveRetentionDays(days: Int) {
        settingsUseCase.saveRetentionDays(days)
        _retentionDays.value = days
        restartCollectorService()
    }

    fun setMockMode(enabled: Boolean) {
        settingsUseCase.setMockModeEnabled(enabled)
        _mockMode.value = enabled
        restartCollectorService()
    }

    fun clearAllLogs() {
        settingsUseCase.clearAllLogs()
        _apps.value = emptyList()
        _logs.value = emptyList()
    }

    private fun startCollectorService() {
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, LogCollectorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    private fun restartCollectorService() {
        val context = getApplication<Application>().applicationContext
        val intent = Intent(context, LogCollectorService::class.java)
        context.stopService(intent)
        startCollectorService()
    }
}
