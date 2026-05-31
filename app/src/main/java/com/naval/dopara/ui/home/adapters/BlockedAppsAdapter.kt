package com.naval.dopara.ui.home.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dopara.R
import com.dopara.data.model.BlockedApp

class BlockedAppsAdapter :
    ListAdapter<BlockedApp, BlockedAppsAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_blocked_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: android.widget.TextView = itemView.findViewById(R.id.tv_blocked_app_name)

        fun bind(app: BlockedApp) {
            tvName.text = app.appName
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<BlockedApp>() {
        override fun areItemsTheSame(oldItem: BlockedApp, newItem: BlockedApp) =
            oldItem.packageName == newItem.packageName
        override fun areContentsTheSame(oldItem: BlockedApp, newItem: BlockedApp) =
            oldItem == newItem
    }
}