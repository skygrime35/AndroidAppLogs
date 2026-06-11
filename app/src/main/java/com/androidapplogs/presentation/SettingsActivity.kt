package com.androidapplogs.presentation

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.ViewModelProvider
import com.androidapplogs.R

class SettingsActivity : AppCompatActivity() {

    private lateinit var viewModel: AppLogsViewModel
    private lateinit var retentionEditText: EditText
    private lateinit var mockModeSwitch: SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        viewModel = ViewModelProvider(this)[AppLogsViewModel::class.java]

        retentionEditText = findViewById(R.id.retentionEditText)
        mockModeSwitch = findViewById(R.id.mockModeSwitch)
        val backButton: ImageButton = findViewById(R.id.backButton)
        val saveRetentionButton: Button = findViewById(R.id.saveRetentionButton)
        val clearDatabaseButton: Button = findViewById(R.id.clearDatabaseButton)

        backButton.setOnClickListener { finish() }

        viewModel.retentionDays.observe(this) { days ->
            retentionEditText.setText(days.toString())
        }

        viewModel.mockMode.observe(this) { isMock ->
            if (mockModeSwitch.isChecked != isMock) {
                mockModeSwitch.isChecked = isMock
            }
        }

        saveRetentionButton.setOnClickListener {
            val daysStr = retentionEditText.text.toString()
            val days = daysStr.toIntOrNull()
            if (days != null && days > 0) {
                viewModel.saveRetentionDays(days)
                Toast.makeText(this, "Retention period updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a valid number of days", Toast.LENGTH_SHORT).show()
            }
        }

        mockModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setMockMode(isChecked)
            val mode = if (isChecked) "Mock Mode (Simulated Logs)" else "Live Mode (ADB / Logcat)"
            Toast.makeText(this, "Switched to $mode", Toast.LENGTH_SHORT).show()
        }

        clearDatabaseButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear Logs")
                .setMessage("Are you sure you want to delete all stored logs? This action cannot be undone.")
                .setPositiveButton("Clear") { _, _ ->
                    viewModel.clearAllLogs()
                    Toast.makeText(this, "Database cleared", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
