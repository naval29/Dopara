package com.naval.dopara.ui.appselection

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dopara.R
import com.dopara.data.model.AppInfo

class AppListAdapter(
    private val onAppClicked: (AppInfo) -> Unit
) : ListAdapter<AppInfo, AppListAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val ivIcon: android.widget.ImageView = itemView.findViewById(R.id.iv_app_icon)
        private val tvName: android.widget.TextView = itemView.findViewById(R.id.tv_app_name)
        private val cbSelected: android.widget.CheckBox = itemView.findViewById(R.id.cb_app_selected)

        fun bind(app: AppInfo) {
            tvName.text = app.appName
            app.icon?.let { ivIcon.setImageDrawable(it) }
            cbSelected.isChecked = app.isSelected

            itemView.setOnClickListener {
                onAppClicked(app)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}