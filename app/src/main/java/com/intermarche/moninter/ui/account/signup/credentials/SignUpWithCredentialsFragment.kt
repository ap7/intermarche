package com.intermarche.moninter.ui.account.signup.credentials

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.activation.EmailActivationManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaMangerImpl
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModel
import com.intermarche.moninter.ui.account.signup.SignUpFlowSharedViewModelFactory
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import com.intermarche.moninter.ui.account.signup.legacy.RequestNewActivationMailServiceDelegate
import com.intermarche.moninter.ui.account.signup.legacy.RequestNewActivationMailServiceDelegateImpl
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SignUpWithCredentialsFragment :
    BaseFragment(),
    SignInDialog.Callbacks,
    RequestNewActivationMailServiceDelegate by RequestNewActivationMailServiceDelegateImpl(),
    RecaptchaManager by RecaptchaMangerImpl() {

    private val args by navArgs<SignUpWithCredentialsFragmentArgs>()

    @Inject
    lateinit var viewModelFactory: SignUpWithCredentialsViewModelFactory
    private val viewModel by viewModels<SignUpWithCredentialsViewModel> { viewModelFactory }

    @Inject
    lateinit var activityViewModelFactory: SignUpFlowSharedViewModelFactory
    private val activityViewModel by activityViewModels<SignUpFlowSharedViewModel> {
        activityViewModelFactory
    }

    private var alertDialog: AlertDialog? = null

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            injector.releaseSignUpComponent()
            if (requireActivity().isTaskRoot && args.isFirstStartup) {
                goTo(HomeActivity.createIntent(requireActivity()))
            }
            requireActivity().finish()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        injector.appComponent().inject(this)
        viewModel.initStateList(
            listOf(
                FormItem.EmailItem(value = activityViewModel.signUpFlowState.email),
                FormItem.PasswordItem(value = activityViewModel.signUpFlowState.password),
            ),
        )
        activityViewModel.updateNumberOfSteps(args.flowType.numberOfSteps)
        activityViewModel.updateStep(SignUpStepCompose.Credentials)
        collectEvents()
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    SignUpWithCredentialsScreenCompose(
                        stepState = activityViewModel.stepState.collectAsStateWithLifecycle().value,
                        uiState = viewModel.uiState.collectAsStateWithLifecycle().value,
                        formUiState = viewModel.observeState().collectAsStateWithLifecycle().value,
                        onUserAction = {
                            when (it) {
                                is SignUpCredentialsInteraction.LoginWithProvider -> {
                                    when (val provider = it.provider) {
                                        is LoginProvider.Apple,
                                        is LoginProvider.Google,
                                        -> {
                                            tagManager.tagInteractionSignUpWithProvider(
                                                provider.trackingLabel,
                                            )
                                            launchSignInFragment(provider)
                                        }

                                        else -> {
                                            Unit
                                        }
                                    }
                                }

                                SignUpCredentialsInteraction.OnBackPressed -> {
                                    backPressedCallback.handleOnBackPressed()
                                }

                                SignUpCredentialsInteraction.ValidateForm -> {
                                    submitForm()
                                }

                                is SignUpCredentialsInteraction.OnEmailModification -> {
                                    lifecycleScope.launch(Dispatchers.IO) {
                                        viewModel.checkAndUpdateField(it.emailItem)
                                    }
                                }

                                is SignUpCredentialsInteraction.OnPasswordModification -> {
                                    lifecycleScope.launch(Dispatchers.IO) {
                                        viewModel.checkAndUpdateField(it.passwordItem)
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

    private fun submitForm() {
        if (!viewModel.validateForm()) return
        viewModel.updateLoading(true)
        checkCaptcha(
            requireActivity(),
            viewModel.captchaKey,
            RecaptchaManager.CaptchaLog.VERIFY_EMAIL,
            {
                viewModel.validateCredentials(it)
            },
            {
                viewModel.updateLoading(false)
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

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        SingleEvent.EmailValidationSuccess -> {
                            viewModel.updateLoading(false)
                            activityViewModel.updateStateWithEmailAndPassword(
                                email = viewModel.getFields()
                                    .firstOrNull { it is FormItem.EmailItem }?.value ?: "",
                                password = viewModel.getFields()
                                    .firstOrNull { it is FormItem.PasswordItem }?.value ?: "",
                            )
                            findNavController().navigate(
                                SignUpWithCredentialsFragmentDirections.fromCredentialsToLoyalty(),
                            )
                        }

                        SingleEvent.ShowResendActivationMailSuccess -> {
                            handleNewActivationMailResponseEvent(requireActivity())
                        }

                        is SingleEvent.ShowResendActivationMailError -> {
                            handleNewActivationMailResponseEvent(requireActivity(), it.throwable) {
                                viewModel.requestNewActivationLink()
                            }
                        }

                        SingleEvent.LaunchSignIn -> {
                            launchSignInFragment()
                        }

                        SingleEvent.RequestNewActivationLink -> {
                            viewModel.requestNewActivationLink()
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(
            requireActivity(),
            backPressedCallback,
        )
    }

    override fun onResume() {
        super.onResume()
        if (EmailActivationManager.isUserHasValidateFormActivation) {
            EmailActivationManager.isUserHasValidateFormActivation = false
            backPressedCallback.handleOnBackPressed()
        }
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        manageNextStep()
    }

    override fun onSignInFailure() {
        requireActivity().displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG,
        )
    }

    private fun manageNextStep() {
        injector.releaseSignUpComponent()
        if (requireActivity().isTaskRoot || args.isFirstStartup) {
            goTo(HomeActivity.createIntent(requireActivity()))
        }
        requireActivity().finish()
    }
}
