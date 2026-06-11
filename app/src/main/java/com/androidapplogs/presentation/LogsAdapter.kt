package com.androidapplogs.presentation

import android.graphics.Color
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.androidapplogs.R
import com.androidapplogs.domain.model.LogEntry
import java.util.Calendar

class LogsAdapter : RecyclerView.Adapter<LogsAdapter.LogViewHolder>() {

    private var items = listOf<LogEntry>()

    fun submitList(list: List<LogEntry>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val logLevelText: TextView = itemView.findViewById(R.id.logLevelText)
        private val logTimeText: TextView = itemView.findViewById(R.id.logTimeText)
        private val logTagText: TextView = itemView.findViewById(R.id.logTagText)
        private val logMessageText: TextView = itemView.findViewById(R.id.logMessageText)

        fun bind(item: LogEntry) {
            logLevelText.text = item.level
            logTagText.text = item.tag
            logMessageText.text = item.message

            val cal = Calendar.getInstance().apply { timeInMillis = item.timestamp }
            val timeString = DateFormat.format("HH:mm:ss", cal).toString()
            val ms = String.format("%03d", cal.get(Calendar.MILLISECOND))
            logTimeText.text = "$timeString.$ms"

            val colorStr = when (item.level.uppercase()) {
                "V" -> "#64748B"
                "D" -> "#3B82F6"
                "I" -> "#10B981"
                "W" -> "#F59E0B"
                "E", "A" -> "#EF4444"
                else -> "#64748B"
            }
            val color = Color.parseColor(colorStr)
            logLevelText.background?.setTint(color)
        }
    }
}
