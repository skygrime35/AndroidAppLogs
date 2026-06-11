package com.androidapplogs.data.db

import com.androidapplogs.domain.model.AppInfo

data class AppInfoTuple(
    val packageName: String,
    val appName: String,
    val logCount: Int,
    val latestLogTimestamp: Long
) {
    fun toDomain(): AppInfo = AppInfo(
        packageName = packageName,
        appName = appName,
        logCount = logCount,
        latestLogTimestamp = latestLogTimestamp
    )
}
