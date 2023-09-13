package com.intermarche.moninter.ui.account.signup.legacy

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SignupIdentityFormProFragmentBinding
import com.intermarche.moninter.domain.CaptchaErrorException
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.signup.EmailAlreadyExistException
import com.intermarche.moninter.domain.account.signup.InactiveAccountException
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.ui.BasePlacesFragment
import com.intermarche.moninter.ui.OnAddressResolved
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaMangerImpl
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SignUpTypeProFragment :
    BasePlacesFragment(),
    FullFormViewModel.Listener,
    OnConnectionFailedListener,
    OnAddressResolved,
    RequestNewActivationMailServiceDelegate by RequestNewActivationMailServiceDelegateImpl(),
    RecaptchaManager by RecaptchaMangerImpl() {

    companion object {
        fun newInstance() = SignUpTypeProFragment()
        const val SHOW_EMAIL_ACTIVATION_PRO = 1350
    }

    private var alertDialog: AlertDialog? = null

    private lateinit var binding: SignupIdentityFormProFragmentBinding

    @Inject
    lateinit var viewModel: SignUpViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.signup_identity_form_pro_fragment,
            container,
            false,
        )
        binding.model = viewModel
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.liveLinkClick.observe(viewLifecycleOwner) { activity?.openCustomTab(it) }
        collectEvents()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        requireActivity().injector.signUpComponent().inject(this)
    }

    override fun onMissingMandatoryInfoError() {
        alertDialog = activity?.showAlertDialog {
            setTitle(R.string.signup_form_alert_title)
            setMessage(R.string.signup_form_alert_body)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun onCountryChanged(country: Country) {
        addressSearchViewModel.countryFilterCode = country.code
    }

    override fun onAddressResolved(address: PlaceSearch.Address) {
        viewModel.form.postCode = address.zipCode.orEmpty()
        viewModel.form.city = address.city.orEmpty()
        lifecycleScope.launch(Dispatchers.IO) {
            viewModel.form.countries.firstOrNull { it.code == address.countryCode }?.let {
                withContext(Dispatchers.Main) {
                    viewModel.form.countryBindable = it.label
                }
            }
        }
    }

    @Suppress("LongMethod")
    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.prefillAddress.collectLatest {
                    getAutoCompleteAddress()?.setText(it)
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.singleEvent.collectLatest {
                    when (it) {
                        is SignUpViewModel.SingleEvent.AccountCreationFailure -> {
                            onAccountCreationError(it.throwable)
                        }

                        SignUpViewModel.SingleEvent.AccountCreationSuccess -> {
                            onAccountCreated()
                        }

                        is SignUpViewModel.SingleEvent.SocialLoginFinalisationFailure -> {
                            onAccountCreationError(it.throwable)
                        }

                        SignUpViewModel.SingleEvent.SocialLoginFinalisationSuccess -> {
                            if (isAdded) {
                                tagManager.tagAccountCreationStatus(true)
                            }
                            requireActivity().goTo(
                                SocialAccountCompletionActivity.finishSocialAccountCompletion(
                                    requireActivity(),
                                    true,
                                ),
                            )
                            requireActivity().injector.releaseSignUpComponent()
                            requireActivity().finish()
                        }

                        SignUpViewModel.SingleEvent.CheckCaptchaForAccountCreation -> {
                            checkCaptcha(
                                requireActivity(),
                                viewModel.captchaKey,
                                RecaptchaManager.CaptchaLog.SIGNUP,
                                { viewModel.submitAccountCreation(it) },
                                {
                                    requireActivity().showAlertDialog {
                                        setTitle(R.string.error_title)
                                        setMessage(R.string.error_tech_message)
                                        setPositiveButton(R.string.understood) { dialog, _ ->
                                            dialog.dismiss()
                                        }
                                    }
                                },
                            )
                        }

                        SignUpViewModel.SingleEvent.ShowResendActivationMailSuccess -> {
                            handleNewActivationMailResponseEvent(requireActivity())
                        }

                        is SignUpViewModel.SingleEvent.ShowResendActivationMailError -> {
                            handleNewActivationMailResponseEvent(requireActivity(), it.throwable) {
                                viewModel.requestNewActivationLink()
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }

    private fun onAccountCreated() {
        if (isAdded) {
            tagManager.tagAccountCreationStatus(true)
        }
        activity?.setResult(Activity.RESULT_OK)
        requireActivity().goTo(
            EmailActivationActivity.createFirstStepIntent(
                requireActivity(),
                viewModel.form.email!!,
            ),
            SHOW_EMAIL_ACTIVATION_PRO,
        )
        requireActivity().injector.releaseSignUpComponent()
        requireActivity().finish()
    }

    private fun onAccountCreationError(error: Throwable) {
        if (isAdded) {
            tagManager.tagAccountCreationStatus(false)
        }

        when (error) {
            is EmailAlreadyExistException -> {
                alertDialog = activity?.showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_already_exist_title)
                    setMessage(R.string.signup_email_error_dialog_already_exist_message)
                    setPositiveButton(R.string.signup_email_error_dialog_already_exist_action) { dialog, _ -> dialog.dismiss() }
                    setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                }
            }

            is CaptchaErrorException -> {
                requireActivity().showAlertDialog {
                    setTitle(R.string.error_title)
                    setMessage(R.string.captcha_error_message)
                    setPositiveButton(R.string.understood) { dialog, _ -> dialog.dismiss() }
                }
            }

            is InactiveAccountException -> {
                alertDialog = activity?.showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_inactive_account_title)
                    setMessage(R.string.signup_email_error_dialog_inactive_account_message)
                    setPositiveButton(
                        R.string.signup_email_error_dialog_inactive_account_action,
                    ) { dialog, _ ->
                        dialog.dismiss()
                        viewModel.requestNewActivationLink()
                    }
                    setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                }
            }

            else -> {
                alertDialog = activity?.showAlertDialog {
                    setTitle(R.string.signup_email_error_dialog_unkown_title)
                    error.message?.let { setMessage(it) }
                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                }
            }
        }
    }

    override val onAddressResolvedListener: OnAddressResolved
        get() = this

    override fun getAutoCompleteAddress(): MaterialAutoCompleteTextView? =
        binding.root.findViewById<MaterialAutoCompleteTextView>(R.id.address_auto_complete)

    override fun updateAddressFieldInViewModel(text: String) {
        viewModel.form.address = text
    }

    override fun updateFromViewModelWithPrimaryAddress(secondAddress: String) {
        super.updateFromViewModelWithPrimaryAddress(secondAddress)
        viewModel.form.address = secondAddress
        viewModel.form.addressValidator.validate(secondAddress, true)
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
        view?.let {
            viewModel.form.validator.setFormRootView(view as ViewGroup)
        }
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.listener === this) {
            viewModel.listener = null
        }
        alertDialog?.dismiss()
    }

    override fun sendScreenTag() {
        super.sendScreenTag()
    }
}
