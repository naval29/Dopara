package com.naval.dopara.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.dopara.R
import com.dopara.ui.common.BaseFragment
import com.dopara.databinding.FragmentStatsBinding

class StatsFragment : BaseFragment<FragmentStatsBinding>() {

    private val viewModel: MainViewModel by viewModels()

    override fun getViewBinding(inflater: LayoutInflater, container: ViewGroup?) =
        FragmentStatsBinding.inflate(inflater, container, false)

    override fun getLayoutRes() = R.layout.fragment_stats

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.todayUsage.observe(viewLifecycleOwner) { usage ->
            binding.tvTotalTime.text = usage
        }

        viewModel.todayScans.observe(viewLifecycleOwner) { scans ->
            binding.tvScanCount.text = scans
        }
    }
}