package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.utils.goTo


class SignUpTypeProFragment : SignUpTypeProBaseFragment() {

    companion object {
        fun newInstance() = SignUpTypeProFragment()
    }

    override val onSuccessValidation = {
        val activity = requireActivity()
        activity.goTo(SignUpTypeProActivity.createIntent(activity))
    }
}