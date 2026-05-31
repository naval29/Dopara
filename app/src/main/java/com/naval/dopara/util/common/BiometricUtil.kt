package com.naval.dopara.util.common

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Utility class for biometric authentication.
 */
object BiometricUtil {

    private const val BIOMETRIC_STRENGTH = BiometricManager.Authenticators.BIOMETRIC_STRONG

    /**
     * Checks if the device supports biometric authentication.
     */
    fun isBiometricAvailable(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)
        return when (biometricManager.canAuthenticate(BIOMETRIC_STRENGTH)) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    /**
     * Shows a biometric prompt for emergency unlock.
     *
     * @param activity The FragmentActivity to host the prompt.
     * @param title    The dialog title.
     * @param subtitle The dialog subtitle.
     * @param onSuccess Called when authentication succeeds.
     * @param onError   Called when authentication fails or is cancelled.
     */
    fun showBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Emergency Unlock",
        subtitle: String = "Authenticate to unlock apps for 15 minutes",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Authentication failed")
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(BIOMETRIC_STRENGTH)
            .setConfirmationRequired(false)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}