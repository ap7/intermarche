package com.intermarche.moninter.ui.checkout.signup

import android.content.Intent
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseActivity
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseActivity.Companion.SHOW_EMAIL_ACTIVATION_PRO
import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseFragment
import com.intermarche.moninter.utils.goTo


class CheckoutSignUpTypeProFragment : SignUpTypeProBaseFragment() {

    companion object {
        fun newInstance() = CheckoutSignUpTypeProFragment()
    }

    override val onSuccessValidation = { startActivityForResult(CheckoutSignUpTypeProActivity.createIntent(requireActivity()), SignUpTypeProBaseActivity.SHOW_PRO_ACTIVITY_EXTRA) }

}