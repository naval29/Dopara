package com.naval.dopara.ui.permissions

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.common.BaseActivity
import com.dopara.ui.facesetup.FaceRegistrationActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PermissionsActivity : BaseActivity<com.dopara.databinding.ActivityPermissionsBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager
    private val viewModel: PermissionsViewModel by viewModels()
    private lateinit var adapter: PermissionsAdapter

    override fun getViewBinding() = com.dopara.databinding.ActivityPermissionsBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_permissions

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        adapter = PermissionsAdapter(viewModel.getPermissionsList()) { permission ->
            viewModel.requestPermission(this, permission)
        }

        binding.rvPermissions.layoutManager = LinearLayoutManager(this)
        binding.rvPermissions.adapter = adapter

        binding.btnContinue.setOnClickListener {
            if (viewModel.areAllPermissionsGranted()) {
                preferencesManager.lastSetupStep = 2
                startActivity(Intent(this, FaceRegistrationActivity::class.java))
                finish()
            } else {
                showToast("Please grant all permissions to continue")
            }
        }

        observePermissions()
    }

    override fun onResume() {
        super.onResume()
        // Refresh permission status when returning from settings
        viewModel.refreshPermissions()
    }

    private fun observePermissions() {
        viewModel.permissions.observe(this) { permissions ->
            adapter.updatePermissions(permissions)
            binding.btnContinue.isEnabled = permissions.all { it.isGranted }
        }
    }
}