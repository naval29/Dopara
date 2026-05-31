package com.naval.dopara.ui.overtime

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.viewModels
import com.dopara.R
import com.dopara.ui.common.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import android.os.Handler
import android.os.Looper

/**
 * Full-screen overlay activity that appears when a blocked app is launched
 * after the daily time limit has been exceeded.
 */
@AndroidEntryPoint
class OvertimeActivity : BaseActivity<com.dopara.databinding.ActivityOvertimeBinding>() {

    private val viewModel: OvertimeViewModel by viewModels()

    override fun getViewBinding() = com.dopara.databinding.ActivityOvertimeBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_overtime

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure as overlay window
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        }

        val blockedPackage = intent.getStringExtra("blocked_package") ?: "unknown"

        viewModel.loadBlockedAppInfo(blockedPackage)

        // Auto-dismiss after 3 seconds and return to home
        Handler(Looper.getMainLooper()).postDelayed({
            finishAndRemoveTask()
        }, 3000)

        binding.btnEmergencyUnlock.setOnClickListener {
            showEmergencyUnlockDialog()
        }
    }

    private fun showEmergencyUnlockDialog() {
        val dialog = EmergencyUnlockDialog()
        dialog.show(supportFragmentManager, "emergency_unlock")
    }

    override fun onBackPressed() {
        // Block back button — user cannot exit this overlay
        // Must wait for auto-dismiss or emergency unlock
    }
}