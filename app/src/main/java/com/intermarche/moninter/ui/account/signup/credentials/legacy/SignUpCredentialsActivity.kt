package com.intermarche.moninter.ui.account.signup.credentials.legacy

import android.content.Context
import com.intermarche.moninter.ui.account.signup.SignUpFlowActivity.Companion.ARG_IS_FIRST_STARTUP
import com.intermarche.moninter.ui.account.signup.legacy.SignUpCredentialsBaseActivity
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpCredentialsActivity : SignUpCredentialsBaseActivity() {

    companion object {
        fun createIntent(
            source: Context,
            isFirstStartup: Boolean = false,
        ) = source.intentFor<SignUpCredentialsActivity>().apply {
            putExtra(ARG_IS_FIRST_STARTUP, isFirstStartup)
        }
    }

    override val onValidationCallback = {
        goTo(SignUpTypeActivity.createIntent(this))
    }
}
