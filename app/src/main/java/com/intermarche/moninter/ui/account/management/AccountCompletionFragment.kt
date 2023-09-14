package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.ui.account.signup.legacy.FullFormFragment
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class AccountCompletionFragment : FullFormFragment(isAccountCompletionFlow = true) {

    companion object {
        fun newInstance() = AccountCompletionFragment()
    }

    @Inject
    override lateinit var viewModel: AccountCompletionViewModel

    override fun onAttach(context: Context) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.form.address.takeUnless { it.isNullOrBlank() }?.let {
            hideAddress()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.singleEvent.collectLatest {
                    when (it) {
                        is AccountCompletionViewModel.SingleEvent.AccountCreationFailure -> {
                            requireActivity().displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(
                                    resources,
                                    true,
                                ),
                            )
                        }

                        AccountCompletionViewModel.SingleEvent.FinishWithSuccess -> {
                            requireActivity().setResult(Activity.RESULT_OK)
                            requireActivity().finish()
                        }

                        is AccountCompletionViewModel.SingleEvent.CreateBillingAddressFailure -> {
                            requireActivity().displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(
                                    resources,
                                    true,
                                ),
                            )
                        }

                        AccountCompletionViewModel.SingleEvent.CreateBillingAddressSuccess -> {
                            viewModel.updateAccount()
                        }
                    }
                }
            }
        }
    }
}
