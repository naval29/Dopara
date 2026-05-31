package com.naval.dopara.ui.appselection

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.common.BaseActivity
import com.dopara.ui.timersetup.TimerSetupActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AppSelectionActivity : BaseActivity<com.dopara.databinding.ActivityAppSelectionBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager
    private val viewModel: AppSelectionViewModel by viewModels()
    private lateinit var adapter: AppListAdapter

    override fun getViewBinding() = com.dopara.databinding.ActivityAppSelectionBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_app_selection

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        adapter = AppListAdapter { appInfo ->
            viewModel.toggleAppSelection(appInfo)
        }

        binding.rvApps.layoutManager = LinearLayoutManager(this)
        binding.rvApps.adapter = adapter

        binding.btnSave.setOnClickListener {
            viewModel.saveSelectedApps()
            preferencesManager.lastSetupStep = 4
            startActivity(Intent(this, TimerSetupActivity::class.java))
            finish()
        }

        observeViewModel()
        viewModel.loadInstalledApps()
    }

    private fun observeViewModel() {
        viewModel.apps.observe(this) { apps ->
            adapter.submitList(apps)
        }

        viewModel.selectedCount.observe(this) { count ->
            binding.tvSelectedCount.text = getString(R.string.app_selection_count, count)
            binding.btnSave.isEnabled = count > 0
        }
    }
}