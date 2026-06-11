package com.androidapplogs.presentation

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.androidapplogs.R

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: AppLogsViewModel
    private lateinit var adapter: AppsAdapter
    private lateinit var searchEditText: EditText
    private lateinit var emptyTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[AppLogsViewModel::class.java]

        searchEditText = findViewById(R.id.searchEditText)
        emptyTextView = findViewById(R.id.emptyTextView)
        val settingsButton: ImageButton = findViewById(R.id.settingsButton)
        val recyclerView: RecyclerView = findViewById(R.id.appsRecyclerView)

        adapter = AppsAdapter { appInfo ->
            val intent = Intent(this, LogActivity::class.java).apply {
                putExtra("package_name", appInfo.packageName)
                putExtra("app_name", appInfo.appName)
            }
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.loadApps(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        viewModel.apps.observe(this) { list ->
            adapter.submitList(list)
            emptyTextView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadApps(searchEditText.text.toString())
    }
}
