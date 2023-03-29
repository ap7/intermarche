package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SignUpTypePartFragment : FullFormFragment() {

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    @Inject
    override lateinit var viewModel: SignUpViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        tagManager.sendSecondViewCreateAccountParticular()
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.prefillAddress.collectLatest {
                    getAutoCompleteAddress()?.setText(it)
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.accountCreationState.collectLatest {
                    when (it) {
                        is FullFormViewModel.SingleEvent.AccountCreationFailure -> {
                            if (isAdded) {
                                tagManager.tagAccountCreationStatus(false)
                            }
                            requireActivity().displaySnackbar(
                                messageString = it.throwable.toCommonErrorString(
                                    resources, true
                                )
                            )
                        }
                        FullFormViewModel.SingleEvent.AccountCreationSuccess -> {
                            onAccountCreated()
                        }
                    }
                }
            }
        }
    }

    private fun onAccountCreated() {
        if (isAdded) {
            tagManager.tagAccountCreationStatus(true)
        }
        if (viewModel.isSocialAccountCompletion) {
            viewModel.syncCart()
            requireActivity().goTo(
                SocialAccountCompletionActivity.finishSocialAccountCompletion(
                    requireActivity(),
                    true
                )
            )
        } else {
            activity?.setResult(Activity.RESULT_OK)
            requireActivity().goTo(
                EmailActivationActivity.createFirstStepIntent(
                    requireActivity(),
                    viewModel.form.email!!
                )
            )
        }
        requireActivity().injector.releaseSignUpComponent()
        requireActivity().finish()
    }
}
