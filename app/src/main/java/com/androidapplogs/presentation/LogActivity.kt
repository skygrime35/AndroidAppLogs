package com.androidapplogs.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.androidapplogs.R
import com.androidapplogs.domain.model.LogEntry

class LogActivity : AppCompatActivity() {

    private lateinit var viewModel: AppLogsViewModel
    private lateinit var adapter: LogsAdapter
    private lateinit var emptyTextView: TextView
    private var allLogs = listOf<LogEntry>()
    private var currentFilter = "ALL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_log)

        val packageName = intent.getStringExtra("package_name") ?: ""
        val appName = intent.getStringExtra("app_name") ?: "Logs"

        viewModel = ViewModelProvider(this)[AppLogsViewModel::class.java]

        val titleText: TextView = findViewById(R.id.titleText)
        titleText.text = getString(R.string.app_logs_title, appName)

        val backButton: ImageButton = findViewById(R.id.backButton)
        val copyButton: Button = findViewById(R.id.copyButton)
        val recyclerView: RecyclerView = findViewById(R.id.logsRecyclerView)
        emptyTextView = findViewById(R.id.emptyLogsTextView)

        adapter = LogsAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        backButton.setOnClickListener { finish() }

        copyButton.setOnClickListener {
            copyLogsToClipboard()
        }

        findViewById<Button>(R.id.filterAllButton).setOnClickListener { setFilter("ALL") }
        findViewById<Button>(R.id.filterVButton).setOnClickListener { setFilter("V") }
        findViewById<Button>(R.id.filterDButton).setOnClickListener { setFilter("D") }
        findViewById<Button>(R.id.filterIButton).setOnClickListener { setFilter("I") }
        findViewById<Button>(R.id.filterWButton).setOnClickListener { setFilter("W") }
        findViewById<Button>(R.id.filterEButton).setOnClickListener { setFilter("E") }

        viewModel.logs.observe(this) { logs ->
            allLogs = logs
            applyFilter()
        }

        viewModel.loadLogs(packageName)
    }

    private fun setFilter(filter: String) {
        currentFilter = filter
        applyFilter()
    }

    private fun applyFilter() {
        val filteredList = if (currentFilter == "ALL") {
            allLogs
        } else {
            allLogs.filter { it.level.equals(currentFilter, ignoreCase = true) }
        }
        adapter.submitList(filteredList)
        emptyTextView.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun copyLogsToClipboard() {
        if (allLogs.isEmpty()) {
            Toast.makeText(this, "No logs to copy", Toast.LENGTH_SHORT).show()
            return
        }
        val textBuilder = StringBuilder()
        for (log in allLogs) {
            textBuilder.append("[${log.level}] ${log.tag}: ${log.message}\n")
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("App Logs", textBuilder.toString())
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, R.string.logs_copied, Toast.LENGTH_SHORT).show()
    }
}
