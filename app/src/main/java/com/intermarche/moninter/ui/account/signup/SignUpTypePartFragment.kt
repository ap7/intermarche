package com.intermarche.moninter.ui.account.signup

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class SignUpTypePartFragment : FullFormFragment(isDisplayingTermsOfService = true, actionLabel = R.string.signup_create_account_cta) {

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    @Inject lateinit var viewModel: SignUpViewModel

    override lateinit var form: FullFormModel
    override val validationAction = { viewModel.createAccount() }

    override val validationCallback = {
        activity.goTo(SignUpSuccessActivity.createIntent(activity, viewModel.form.email!!))
        activity.injector.releaseSignUpComponent()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
        form = viewModel.form
    }
}
