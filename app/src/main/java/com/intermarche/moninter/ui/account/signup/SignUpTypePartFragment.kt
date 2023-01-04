package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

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

    override fun onAccountCreated() {
        if (isAdded) {
            tagManager.tagEvent(
                appellant = getString(R.string.interaction_account_creation_identity_create),
                eventLabel = getString(R.string.event_label_succes)
            )
        }
        activity?.setResult(Activity.RESULT_OK)
        if (viewModel.isSocialAccountCompletion) {
            requireActivity().goTo(
                HomeActivity.createIntent(requireActivity(), showAccountCreationConfirmation = true)
            )
        } else {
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

    override fun onError(error: Throwable) {
        if (isAdded) {
            tagManager.tagEvent(
                appellant = getString(R.string.interaction_account_creation_identity_create),
                eventLabel = getString(R.string.event_label_fail)
            )
        }
        super.onError(error)
    }
}
