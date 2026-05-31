package com.naval.dopara.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.common.BaseActivity
import com.dopara.ui.permissions.PermissionsActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : BaseActivity<com.dopara.databinding.ActivityOnboardingBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager
    private val viewModel: OnboardingViewModel by viewModels()

    override fun getViewBinding() = com.dopara.databinding.ActivityOnboardingBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_onboarding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pagerAdapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter
        binding.dotsIndicator.attachTo(binding.viewPager)

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < OnboardingPagerAdapter.NUM_PAGES - 1) {
                binding.viewPager.currentItem = binding.viewPager.currentItem + 1
            } else {
                completeOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener {
            completeOnboarding()
        }

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == OnboardingPagerAdapter.NUM_PAGES - 1) {
                    binding.btnNext.text = getString(R.string.onboarding_get_started)
                } else {
                    binding.btnNext.text = getString(R.string.onboarding_next)
                }
            }
        })
    }

    private fun completeOnboarding() {
        preferencesManager.lastSetupStep = 1
        startActivity(Intent(this, PermissionsActivity::class.java))
        finish()
    }
}