package com.intermarche.moninter.ui.account.signup


class SignUpTypeProFragment : SignUpTypeProBaseFragment() {

    companion object {
        fun newInstance() = SignUpTypeProFragment()
    }

    override val onSuccessValidation = {
        val activity = requireActivity()
        startActivityForResult(SignUpTypeProActivity.createIntent(activity), SignUpTypeProBaseActivity.SHOW_PRO_ACTIVITY_EXTRA)
    }
}