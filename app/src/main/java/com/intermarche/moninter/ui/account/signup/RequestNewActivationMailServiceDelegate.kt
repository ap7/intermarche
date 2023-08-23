package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar

interface RequestNewActivationMailServiceDelegate {
    fun handleNewActivationMailResponseEvent(
        activity: Activity,
        event: SignUpViewModel.SingleEvent,
        onRetryClick: () -> Unit,
    )
}

class RequestNewActivationMailServiceDelegateImpl : RequestNewActivationMailServiceDelegate {
    override fun handleNewActivationMailResponseEvent(
        activity: Activity,
        event: SignUpViewModel.SingleEvent,
        onRetryClick: () -> Unit,
    ) {
        when (event) {
            SignUpViewModel.SingleEvent.ShowResendActivationMailSuccess -> {
                activity.showAlertDialog {
                    setTitle(R.string.signup_resend_activation_mail_success_title)
                    setMessage(R.string.signup_resend_activation_mail_success_message)
                    setPositiveButton(R.string.close_dialog) { dialog, _ ->
                        dialog.dismiss()
                    }
                }
            }
            is SignUpViewModel.SingleEvent.ShowResendActivationMailError -> {
                activity.displaySnackbar(
                    messageString = event.throwable.toCommonErrorString(activity.resources),
                    duration = Snackbar.LENGTH_LONG,
                    actionLabelRes = R.string.retry,
                    action = {
                        onRetryClick.invoke()
                    },
                )
            }
            else -> Unit
        }
    }
}
