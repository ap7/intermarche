package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class CheckoutSignUpTypeProActivity : SignUpTypeProBaseActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutSignUpTypeProActivity>()
    }

    override val onSuccessValidation = {
        goTo(EmailActivationActivity.createFirstStepIntent(this, viewModel.form.email!!))
        finish()
    }

}
