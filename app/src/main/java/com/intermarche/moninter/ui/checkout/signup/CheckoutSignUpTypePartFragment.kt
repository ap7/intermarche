package com.intermarche.moninter.ui.checkout.signup

import android.content.Context
import android.content.Intent
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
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

    @Inject
    lateinit var viewModel: SignUpViewModel

    override lateinit var form: FullFormModel
    override val validationAction = { viewModel.createAccount() }

    override val validationCallback = {
        requireActivity().let {
            it.goTo(EmailActivationActivity.createFirstStepIntent(it, form.email!!).apply {
                addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)
            })
            it.injector.releaseSignUpComponent()
            it.finish()

        }
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
        form = viewModel.form
    }
}
