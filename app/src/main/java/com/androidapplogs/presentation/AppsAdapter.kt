package com.androidapplogs.presentation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.androidapplogs.R
import com.androidapplogs.domain.model.AppInfo

class AppsAdapter(private val onClick: (AppInfo) -> Unit) :
    RecyclerView.Adapter<AppsAdapter.AppViewHolder>() {

    private var items = listOf<AppInfo>()

    fun submitList(list: List<AppInfo>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appNameText: TextView = itemView.findViewById(R.id.appNameText)
        private val packageNameText: TextView = itemView.findViewById(R.id.packageNameText)
        private val logCountText: TextView = itemView.findViewById(R.id.logCountText)

        fun bind(item: AppInfo) {
            appNameText.text = item.appName
            packageNameText.text = item.packageName
            val logLabel = if (item.logCount == 1) "1 log" else "${item.logCount} logs"
            logCountText.text = logLabel
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
