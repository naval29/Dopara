package com.naval.dopara.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.common.BaseActivity
import com.dopara.ui.home.MainActivity
import com.dopara.ui.onboarding.OnboardingActivity
import com.dopara.ui.permissions.PermissionsActivity
import com.dopara.util.common.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SplashActivity : BaseActivity<com.dopara.databinding.ActivitySplashBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager

    override fun getViewBinding() = com.dopara.databinding.ActivitySplashBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_splash

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show splash for a short duration, then route to the appropriate screen
        Handler(Looper.getMainLooper()).postDelayed({
            routeToNextScreen()
        }, Constants.SPLASH_DURATION_MS)
    }

    private fun routeToNextScreen() {
        val nextActivity = when {
            !preferencesManager.isSetupCompleted -> {
                when (preferencesManager.lastSetupStep) {
                    0 -> OnboardingActivity::class.java
                    1 -> PermissionsActivity::class.java
                    2 -> com.dopara.ui.facesetup.FaceRegistrationActivity::class.java
                    3 -> com.dopara.ui.appselection.AppSelectionActivity::class.java
                    4 -> com.dopara.ui.timersetup.TimerSetupActivity::class.java
                    else -> OnboardingActivity::class.java
                }
            }
            else -> MainActivity::class.java
        }

        startActivity(Intent(this, nextActivity))
        finish()
    }
}