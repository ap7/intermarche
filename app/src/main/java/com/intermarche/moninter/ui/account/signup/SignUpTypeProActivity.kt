package com.intermarche.moninter.ui.account.signup

import android.content.Context
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpTypeProActivity : SignUpTypeProBaseActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpTypeProActivity>()
    }

    override val onSuccessValidation = { goTo(SignUpSuccessActivity.createIntent(this, viewModel.form.email!!)) }
}
