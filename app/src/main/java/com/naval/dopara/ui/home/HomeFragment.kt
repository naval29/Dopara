package com.naval.dopara.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.dopara.R
import com.dopara.ui.common.BaseFragment
import com.dopara.databinding.FragmentHomeBinding
import com.dopara.util.common.Constants
import kotlinx.coroutines.launch

class HomeFragment : BaseFragment<FragmentHomeBinding>() {

    private val viewModel: MainViewModel by viewModels()

    override fun getViewBinding(inflater: LayoutInflater, container: ViewGroup?) =
        FragmentHomeBinding.inflate(inflater, container, false)

    override fun getLayoutRes() = R.layout.fragment_home

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe timer state
        viewModel.timerState.observe(viewLifecycleOwner) { state ->
            updateTimerUI(state)
        }

        binding.btnPauseResume.setOnClickListener {
            viewModel.togglePauseResume()
        }
    }

    private fun updateTimerUI(state: com.dopara.data.model.TimerState) {
        binding.circularTimer.setTime(state.totalTimeMillis, state.remainingTimeMillis)

        when {
            state.isExpired -> {
                binding.tvTimerStatus.text = getString(R.string.home_timer_expired)
                binding.tvTimerStatus.setTextColor(Constants.TIMER_COLOR_RED)
                binding.btnPauseResume.text = getString(R.string.home_reset_timer)
            }
            state.isPaused -> {
                binding.tvTimerStatus.text = getString(R.string.home_timer_paused)
                binding.tvTimerStatus.setTextColor(Constants.TIMER_COLOR_YELLOW)
                binding.btnPauseResume.text = getString(R.string.home_resume_timer)
            }
            else -> {
                binding.tvTimerStatus.text = getString(R.string.home_timer_active)
                binding.tvTimerStatus.setTextColor(Constants.TIMER_COLOR_GREEN)
                binding.btnPauseResume.text = getString(R.string.home_pause_timer)
            }
        }
    }
}