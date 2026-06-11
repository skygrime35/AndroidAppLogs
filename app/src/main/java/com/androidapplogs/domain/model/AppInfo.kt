package com.androidapplogs.domain.model

data class AppInfo(
    val packageName: String,
    val appName: String,
    val logCount: Int = 0,
    val latestLogTimestamp: Long = 0L
)
