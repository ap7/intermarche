package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.ui.account.signup.FullFormFragment
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AccountCompletionFragment : FullFormFragment() {

    companion object {
        fun newInstance() = AccountCompletionFragment()
    }

    @Inject
    override lateinit var viewModel: AccountCompletionViewModel

    override fun onAccountCreated() {
        requireActivity().injector.releaseSignUpComponent()
        requireActivity().setResult(Activity.RESULT_OK)
        requireActivity().finish()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.form.address.takeUnless { it.isNullOrBlank() }?.let {
            getAutoCompleteAddress().setText(it)
        }
    }
}
