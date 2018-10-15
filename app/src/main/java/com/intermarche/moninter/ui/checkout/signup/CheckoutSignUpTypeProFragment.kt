package com.intermarche.moninter.ui.checkout.signup

import com.intermarche.moninter.ui.account.signup.SignUpTypeProBaseFragment
import com.intermarche.moninter.utils.goTo


class CheckoutSignUpTypeProFragment : SignUpTypeProBaseFragment() {

    companion object {
        fun newInstance() = CheckoutSignUpTypeProFragment()
    }

    override val onSuccessValidation = { requireActivity().goTo(CheckoutSignUpTypeProActivity.createIntent(requireActivity())) }

}