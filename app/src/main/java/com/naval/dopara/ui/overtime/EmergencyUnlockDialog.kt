package com.naval.dopara.ui.overtime

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.dopara.R
import com.dopara.util.common.BiometricUtil

/**
 * Dialog shown when user requests emergency unlock via biometric authentication.
 */
class EmergencyUnlockDialog : DialogFragment() {

    private var unlockCallback: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_emergency_unlock, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity()
        if (BiometricUtil.isBiometricAvailable(activity)) {
            BiometricUtil.showBiometricPrompt(
                activity = activity as androidx.fragment.app.FragmentActivity,
                onSuccess = {
                    // Trigger emergency unlock
                    (activity as? OvertimeActivity)?.let {
                        it.finishAndRemoveTask()
                    }
                    dismiss()
                },
                onError = { error ->
                    dismiss()
                }
            )
        } else {
            // No biometric available — just dismiss
            dismiss()
        }
    }
}