package com.androidapplogs.data.service

import android.content.Context
import android.util.Log
import com.androidapplogs.domain.model.LogEntry
import com.androidapplogs.domain.repository.LogRepository
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Calendar

class LogcatReader(
    private val context: Context,
    private val repository: LogRepository
) {
    private var process: Process? = null
    private var isRunning = false
    private val pidToPackageMap = mutableMapOf<Int, Pair<String, String>>()
    private var lastMapUpdateTime = 0L

    fun start() {
        if (isRunning) return
        isRunning = true
        Thread {
            try {
                updateProcessMap()
                // Clear logcat buffer to avoid duplicates
                try {
                    Runtime.getRuntime().exec("logcat -c").waitFor()
                } catch (e: Exception) {
                    // Ignore if permission denied
                }

                process = Runtime.getRuntime().exec("logcat -v threadtime")
                val reader = BufferedReader(InputStreamReader(process!!.inputStream))
                var line: String?
                val logsToInsert = mutableListOf<LogEntry>()
                var lastInsertTime = System.currentTimeMillis()

                while (isRunning) {
                    line = reader.readLine() ?: break
                    val logEntry = parseLine(line)
                    if (logEntry != null) {
                        logsToInsert.add(logEntry)
                    }

                    val now = System.currentTimeMillis()
                    if (logsToInsert.size >= 50 || (now - lastInsertTime > 1000 && logsToInsert.isNotEmpty())) {
                        repository.insertLogs(logsToInsert.toList())
                        logsToInsert.clear()
                        lastInsertTime = now
                        
                        if (now - lastMapUpdateTime > 10000) {
                            updateProcessMap()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("LogcatReader", "Error reading logcat", e)
            } finally {
                stop()
            }
        }.start()
    }

    fun stop() {
        isRunning = false
        process?.destroy()
        process = null
    }

    private fun updateProcessMap() {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager ?: return
        val pm = context.packageManager
        val runningProcesses = am.runningAppProcesses ?: return

        for (proc in runningProcesses) {
            val pkg = proc.pkgList?.firstOrNull() ?: proc.processName
            var appName = pkg
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                appName = pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                // Keep package name as fallback
            }
            pidToPackageMap[proc.pid] = Pair(pkg, appName)
        }
        lastMapUpdateTime = System.currentTimeMillis()
    }

    private fun parseLine(line: String): LogEntry? {
        if (line.length < 32) return null
        try {
            val dateStr = line.substring(0, 5) // e.g. "06-11"
            val timeStr = line.substring(6, 18) // e.g. "07:08:02.123"
            
            val parts = line.substring(19).trim().split(Regex("\\s+"), limit = 4)
            if (parts.size < 4) return null
            
            val pid = parts[0].toIntOrNull() ?: return null
            val level = parts[2]
            
            val tagAndMsg = parts[3]
            val colonIndex = tagAndMsg.indexOf(':')
            if (colonIndex == -1) return null
            val tag = tagAndMsg.substring(0, colonIndex).trim()
            val msg = tagAndMsg.substring(colonIndex + 1).trim()

            val (pkg, appName) = pidToPackageMap[pid] ?: Pair("unknown", "Unknown Process")

            val calendar = Calendar.getInstance()
            val currentYear = calendar.get(Calendar.YEAR)
            val month = dateStr.substring(0, 2).toInt() - 1
            val day = dateStr.substring(3, 5).toInt()
            val hour = timeStr.substring(0, 2).toInt()
            val min = timeStr.substring(3, 5).toInt()
            val sec = timeStr.substring(6, 8).toInt()
            val ms = timeStr.substring(9, 12).toInt()

            calendar.set(currentYear, month, day, hour, min, sec)
            calendar.set(Calendar.MILLISECOND, ms)

            return LogEntry(
                packageName = pkg,
                appName = appName,
                timestamp = calendar.timeInMillis,
                level = level,
                tag = tag,
                message = msg
            )
        } catch (e: Exception) {
            return null
        }
    }
}
