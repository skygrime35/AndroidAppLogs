package com.androidapplogs.domain.model

data class LogEntry(
    val id: Long? = null,
    val packageName: String,
    val appName: String,
    val timestamp: Long,
    val level: String,
    val tag: String,
    val message: String
)
