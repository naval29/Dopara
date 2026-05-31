package com.naval.dopara.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.dopara.R
import com.dopara.ui.common.BaseFragment
import com.dopara.databinding.FragmentBlockedAppsBinding
import com.dopara.ui.home.adapters.BlockedAppsAdapter

class BlockedAppsFragment : BaseFragment<FragmentBlockedAppsBinding>() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: BlockedAppsAdapter

    override fun getViewBinding(inflater: LayoutInflater, container: ViewGroup?) =
        FragmentBlockedAppsBinding.inflate(inflater, container, false)

    override fun getLayoutRes() = R.layout.fragment_blocked_apps

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BlockedAppsAdapter()
        binding.rvBlockedApps.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBlockedApps.adapter = adapter

        viewModel.blockedApps.observe(viewLifecycleOwner) { apps ->
            adapter.submitList(apps)
            binding.tvEmpty.visibility = if (apps.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}