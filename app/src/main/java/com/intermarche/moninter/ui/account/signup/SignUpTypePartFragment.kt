package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.CaptchaErrorException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseBarCodeScannerActivity
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.activation.LoyaltyErrorCase
import com.intermarche.moninter.ui.account.loyalty.LoyaltyTosActivity
import com.intermarche.moninter.ui.account.loyalty.SimpleBarCodeScannerActivity
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaManager
import com.intermarche.moninter.ui.account.recaptcha.RecaptchaMangerImpl
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardChoicesCompose
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltySingleEvent
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.findView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SignUpTypePartFragment :
    FullFormFragment(),
    RecaptchaManager by RecaptchaMangerImpl() {

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    @Inject
    override lateinit var viewModel: SignUpViewModel

    private val tosLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val tos = it.data?.parcelable<LoyaltyTosData>(LoyaltyTosActivity.TOS_EXTRA_KEY)
            tos?.let {
                viewModel.tos = it
                viewModel.updateLoyaltyStateWithCGUResult(true)
            }
        }

    private val cardScannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val code = it.data?.getStringExtra(BaseBarCodeScannerActivity.EXTRA_BARCODE)
            viewModel.checkAndUpdateCardNumber(code ?: "")
        }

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
        initLoyaltySection()
        collectEvents()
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
                            if (it.throwable is LoyaltyException) {
                                onAccountCreated(it.throwable.type)
                            } else {
                                onAccountCreationFailure(it.throwable)
                            }
                        }

                        SignUpViewModel.SingleEvent.AccountCreationSuccess -> {
                            onAccountCreated()
                        }

                        is SignUpViewModel.SingleEvent.SocialLoginFinalisationFailure -> {
                            onAccountCreationFailure(it.throwable)
                        }

                        SignUpViewModel.SingleEvent.SocialLoginFinalisationSuccess -> {
                            if (isAdded) {
                                tagManager.tagAccountCreationStatus(true)
                            }
                            requireActivity().goTo(
                                SocialAccountCompletionActivity.finishSocialAccountCompletion(
                                    requireActivity(),
                                    true
                                )
                            )
                            requireActivity().injector.releaseSignUpComponent()
                            requireActivity().finish()
                        }

                        is SignUpViewModel.SingleEvent.SocialLoginCardCreationFailure -> {
                            if (it.throwable is LoyaltyException) {
                                onAccountCreated(it.throwable.type, true)
                            } else {
                                onAccountCreated(LoyaltyException.Type.UNKNOWN_ERROR, true)
                            }
                        }

                        is SignUpViewModel.SingleEvent.SocialLoginCardLinkingFailure -> {
                            if (it.throwable is LoyaltyException) {
                                onAccountCreated(it.throwable.type, true)
                            } else {
                                onAccountCreated(LoyaltyException.Type.UNKNOWN_ERROR, true)
                            }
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
                                }
                            )
                        }

                        else -> Unit
                    }
                }
            }
        }
    }

    private fun initLoyaltySection() {
        findView<ComposeView>(R.id.full_form_loyalty_compose).apply {
            if (FeatureFlippingConfig.isLoyaltyInAccountCreationEnabled()) {
                setContent {
                    MonInterTheme {
                        LoyaltyCardChoicesCompose(
                            state = viewModel.observeState(),
                            event = {
                                when (it) {
                                    is LoyaltySingleEvent.OnLoyaltyChoice -> {
                                        viewModel.updateLoyaltyChoice(it.uiLoyaltyChoiceState)
                                    }

                                    LoyaltySingleEvent.ScanCard -> {
                                        cardScannerLauncher.launch(
                                            SimpleBarCodeScannerActivity.createIntent(
                                                requireActivity(),
                                                null
                                            )
                                        )
                                    }

                                    LoyaltySingleEvent.ShowCGU -> {
                                        tosLauncher.launch(
                                            LoyaltyTosActivity.createIntent(
                                                source = requireActivity(),
                                                withResult = true
                                            )
                                        )
                                    }

                                    is LoyaltySingleEvent.OnCheckCGU -> {
                                        viewModel.updateLoyaltyStateWithCGUResult(it.value)
                                    }

                                    is LoyaltySingleEvent.OnCardNumberChange -> {
                                        viewModel.checkAndUpdateCardNumber(it.number)
                                    }
                                }
                            }
                        )
                    }
                }
                show()
            } else {
                go()
            }
        }
    }

    private fun onAccountCreated(
        type: LoyaltyException.Type? = null,
        isSocialAccountFlow: Boolean = false
    ) {
        if (isAdded) {
            tagManager.tagAccountCreationStatus(true)
        }
        activity?.setResult(Activity.RESULT_OK)
        val loyaltyErrorCase = type?.let {
            viewModel.getSelectedChoice()?.let {
                when (it) {
                    is UiLoyaltyChoiceState.AttachCardOption ->
                        LoyaltyErrorCase.CardLinking(type, isSocialAccountFlow)

                    is UiLoyaltyChoiceState.CardCreationOption ->
                        LoyaltyErrorCase.CardCreation(type, isSocialAccountFlow)

                    else -> null
                }
            }
        }
        requireActivity().goTo(
            EmailActivationActivity.createFirstStepIntent(
                requireActivity(),
                viewModel.form.email!!,
                loyaltyErrorCase = loyaltyErrorCase
            )
        )
        requireActivity().injector.releaseSignUpComponent()
        requireActivity().finish()
    }

    private fun onAccountCreationFailure(throwable: Throwable) {
        if (isAdded) {
            tagManager.tagAccountCreationStatus(false)
        }
        when (throwable) {
            is CaptchaErrorException -> {
                requireActivity().showAlertDialog {
                    setTitle(R.string.error_title)
                    setMessage(R.string.captcha_error_message)
                    setPositiveButton(R.string.understood) { dialog, _ -> dialog.dismiss() }
                }
            }

            else -> requireActivity().displaySnackbar(
                messageString = throwable.toCommonErrorString(
                    resources,
                    true
                )
            )
        }
    }
}
