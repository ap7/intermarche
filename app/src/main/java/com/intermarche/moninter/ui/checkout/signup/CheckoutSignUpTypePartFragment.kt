package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import android.content.Intent
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.FullFormFragment
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.account.signup.SignUpViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class CheckoutSignUpTypePartFragment : FullFormFragment(isDisplayingTermsOfService = true, actionLabel = R.string.signup_create_account_cta) {

    companion object {
        fun newInstance() = CheckoutSignUpTypePartFragment()
    }

    @Inject lateinit var viewModel: SignUpViewModel

    override lateinit var form: FullFormModel
    override val validationAction = { viewModel.createAccount() }

    override val validationCallback = {
        activity.goTo(CheckoutSignUpSuccessActivity.createIntent(activity, form.email!!).apply {
            addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)
        })
        activity.injector.releaseSignUpComponent()
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
        form = viewModel.form
    }
}
