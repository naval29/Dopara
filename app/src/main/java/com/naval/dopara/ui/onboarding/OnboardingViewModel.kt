package com.naval.dopara.ui.onboarding

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {
    // Onboarding state is managed by the ViewPager2 adapter directly.
    // This ViewModel exists for future extensions (e.g., analytics, completion tracking).
}