package com.intermarche.moninter.ui.account.signup

import android.content.Context
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor


class SignUpCredentialsActivity : SignUpCredentialsBaseActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpCredentialsActivity>()
    }

    override val onValidationCallback = { goTo(SignUpTypeActivity.createIntent(this)) }
}