package com.naval.dopara.ui.permissions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.dopara.R

class PermissionsAdapter(
    private var permissions: List<PermissionItem>,
    private val onEnableClick: (PermissionItem) -> Unit
) : RecyclerView.Adapter<PermissionsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_permission, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(permissions[position])
    }

    override fun getItemCount(): Int = permissions.size

    fun updatePermissions(newPermissions: List<PermissionItem>) {
        this.permissions = newPermissions
        notifyDataSetChanged()
    }

    inner class ViewHolder(android.view.View itemView) : RecyclerView.ViewHolder(itemView) {
        private val tvName: android.widget.TextView = itemView.findViewById(R.id.tv_permission_name)
        private val tvDesc: android.widget.TextView = itemView.findViewById(R.id.tv_permission_desc)
        private val btnEnable: android.widget.Button = itemView.findViewById(R.id.btn_permission_enable)
        private val tvStatus: android.widget.TextView = itemView.findViewById(R.id.tv_permission_status)

        fun bind(permission: PermissionItem) {
            tvName.text = permission.name
            tvDesc.text = permission.description
            tvStatus.text = if (permission.isGranted) "✓ Granted" else "Not Granted"
            btnEnable.isEnabled = !permission.isGranted
            btnEnable.text = if (permission.isGranted) "Granted" else "Enable"
            btnEnable.setOnClickListener { onEnableClick(permission) }
        }
    }
}

data class PermissionItem(
    val key: String,
    val name: String,
    val description: String,
    val isGranted: Boolean = false,
    val isSpecialPermission: Boolean = false // accessibility, usage, overlay
)