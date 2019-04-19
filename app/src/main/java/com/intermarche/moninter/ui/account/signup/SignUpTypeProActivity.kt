package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpTypeProActivity : SignUpTypeProBaseActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<SignUpTypeProActivity>()
    }

    override val onSuccessValidation = {
        goTo(EmailActivationActivity.createFirstStepIntent(this, viewModel.form.email!!), SHOW_EMAIL_ACTIVATION_PRO)
        setResult(Activity.RESULT_OK)
        finish()
    }
}
