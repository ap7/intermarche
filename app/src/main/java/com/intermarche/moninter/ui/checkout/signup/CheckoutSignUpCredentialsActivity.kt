package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsBaseActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor


class CheckoutSignUpCredentialsActivity : SignUpCredentialsBaseActivity() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<CheckoutSignUpCredentialsActivity>()
    }

    override val onValidationCallback = {
        goTo(CheckoutSignUpTypeActivity.createIntent(this))
        finish()
    }


    override fun onBackPressed() {
        tagManager.sendAccountCreationAborted()
        super.onBackPressed()
    }
}