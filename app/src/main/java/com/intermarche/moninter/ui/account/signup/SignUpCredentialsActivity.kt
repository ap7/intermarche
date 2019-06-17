package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.content.Intent
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor


class SignUpCredentialsActivity : SignUpCredentialsBaseActivity() {

    companion object {
        fun createIntent(source: Context,
                         isFirstStartup: Boolean = false) = source.intentFor<SignUpCredentialsActivity>().apply {
            putExtra(ARG_IS_FIRST_STARTUP, isFirstStartup)
            addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)

        }
    }


    override val onValidationCallback = {
        goTo(SignUpTypeActivity.createIntent(this))
        if (!isFirstStartup) {
            finish()
        }
    }

}