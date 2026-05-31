package com.naval.dopara.ui.timersetup

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.common.BaseActivity
import com.dopara.ui.home.MainActivity
import com.dopara.util.common.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TimerSetupActivity : BaseActivity<com.dopara.databinding.ActivityTimerSetupBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager
    private val viewModel: TimerSetupViewModel by viewModels()

    override fun getViewBinding() = com.dopara.databinding.ActivityTimerSetupBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_timer_setup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Preset buttons
        binding.btnPreset30.setOnClickListener { onPresetSelected(30) }
        binding.btnPreset60.setOnClickListener { onPresetSelected(60) }
        binding.btnPreset120.setOnClickListener { onPresetSelected(120) }
        binding.btnPreset180.setOnClickListener { onPresetSelected(180) }

        binding.btnStartMonitoring.setOnClickListener {
            val minutes = viewModel.getSelectedMinutes()
            viewModel.saveTimerLimit(minutes)

            // Mark setup as complete
            preferencesManager.lastSetupStep = 5
            preferencesManager.isSetupCompleted = true

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        onPresetSelected(Constants.TIMER_DEFAULT_MINUTES.toInt())
    }

    private fun onPresetSelected(minutes: Int) {
        viewModel.setSelectedMinutes(minutes)
        updatePresetsUI(minutes)
        binding.tvSelectedTime.text = formatTime(minutes)
    }

    private fun updatePresetsUI(selected: Int) {
        binding.btnPreset30.isSelected = selected == 30
        binding.btnPreset60.isSelected = selected == 60
        binding.btnPreset120.isSelected = selected == 120
        binding.btnPreset180.isSelected = selected == 180
    }

    private fun formatTime(minutes: Int): String {
        return if (minutes >= 60) {
            val hours = minutes / 60
            val mins = minutes % 60
            if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
        } else {
            "${minutes}m"
        }
    }
}