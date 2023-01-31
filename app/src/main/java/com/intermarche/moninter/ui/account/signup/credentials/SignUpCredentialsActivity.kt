package com.intermarche.moninter.ui.account.signup.credentials

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsBaseActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpCredentialsActivity : SignUpCredentialsBaseActivity() {

    companion object {
        const val EMAIL_ARG = "newEmail"
        const val PASSWORD_ARG = "newPassword"
        fun createIntent(
            source: Context,
            isFirstStartup: Boolean = false,
            isFromLoyalty: Boolean = false
        ) = source.intentFor<SignUpCredentialsActivity>().apply {
            putExtra(ARG_IS_FIRST_STARTUP, isFirstStartup)
            putExtra(ARG_FROM_LOYALTY, isFromLoyalty)
            if (!isFromLoyalty) {
                addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)
            }
        }
    }

    override val onValidationCallback = {
        if (isFromLoyalty) {
            setResult(
                Activity.RESULT_OK,
                Intent().apply {
                    putExtra(EMAIL_ARG, viewModel.form.email)
                    putExtra(PASSWORD_ARG, viewModel.form.password)
                }
            )
            finish()
        } else {
            goTo(SignUpTypeActivity.createIntent(this))
        }
    }
}
