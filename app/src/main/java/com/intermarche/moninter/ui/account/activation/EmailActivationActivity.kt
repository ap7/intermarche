package com.intermarche.moninter.ui.account.activation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.analytics.SCREEN_EVENT_ALREADY_ACTIVATED
import com.intermarche.moninter.core.analytics.SCREEN_EVENT_CONFIRMATION
import com.intermarche.moninter.core.analytics.SCREEN_EVENT_SUCCESS
import com.intermarche.moninter.data.network.account.activation.EmailAlreadyActivatedException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.activation.Step.AccountAlreadyActivatedErrorCase
import com.intermarche.moninter.ui.account.activation.Step.FirstStep
import com.intermarche.moninter.ui.account.activation.Step.OtherErrorCase
import com.intermarche.moninter.ui.account.activation.Step.SecondStep
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.android.generateTextWithLink
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.showAutoFillConfirmation
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import proguard.annotation.Keep
import javax.inject.Inject
import kotlin.properties.Delegates

class EmailActivationActivity :
    BaseActivity(R.layout.generic_compose_view),
    SignInDialog.Callbacks {

    companion object {
        const val EMAIL_EXTRA = "newEmail"
        const val LOYALTY_ERROR_CASE_KEY = "LOYALTY_ERROR_CASE_KEY"
        fun createFirstStepIntent(
            source: Activity,
            email: String,
            loyaltyErrorCase: LoyaltyErrorCase? = null,
        ): Intent {
            return source.intentFor<EmailActivationActivity>().apply {
                putExtra(EMAIL_EXTRA, email)
                putExtra(LOYALTY_ERROR_CASE_KEY, loyaltyErrorCase)
            }
        }

        fun createIntentWithUri(source: Activity, uri: Uri): Intent {
            return source.intentFor<EmailActivationActivity>().apply {
                data = uri
            }
        }
    }

    @Inject
    lateinit var factory: EmailActivationViewModelFactory
    private val viewModel by viewModels<EmailActivationViewModel> { factory }

    private var stateName: String? = null
    var token: String = ""

    private var step by Delegates.observable<Step>(FirstStep) { _, _, newValue ->
        when (newValue) {
            is FirstStep -> {
                generateFirstStepUi()
            }

            is SecondStep -> {
                launchActivation()
            }

            is AccountAlreadyActivatedErrorCase -> {
                val uiTemplate = UiTemplate(
                    title = getString(string.email_activation_header_account_already_activated),
                    descriptionSection = DescriptionSection(
                        message = getString(string.email_activation_body_already_activated),
                    ),
                    primaryButton = UiButton(
                        title = getString(string.confirmation_screen_signup),
                        interaction = UiConfirmationScreenInteraction.Login,
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home,
                    ),
                )
                stateName = SCREEN_EVENT_ALREADY_ACTIVATED
                viewModel.updateStateWithTemplate(uiTemplate)
            }

            is OtherErrorCase -> {
                val uiTemplate = UiTemplate(
                    title = getString(string.email_activation_error_header),
                    descriptionSection = DescriptionSection(
                        message = getString(string.email_activation_error_body),
                    ),
                    primaryButton = UiButton(
                        title = getString(string.retry),
                        interaction = UiConfirmationScreenInteraction.RetryActivation,
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home,
                    ),
                    indicationMessage = getString(string.confirmation_screen_cookies_text),
                )
                stateName = SCREEN_EVENT_SUCCESS
                viewModel.updateStateWithTemplate(uiTemplate)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                EmailActivationScreenCompose(
                    confirmationScreenUi = viewModel.uiState.collectAsStateWithLifecycle(),
                ) {
                    when (it) {
                        UiConfirmationScreenInteraction.GoBack -> {
                            setResult(Activity.RESULT_OK)
                            handleBack()
                        }

                        UiConfirmationScreenInteraction.GoToSav -> {
                            goTo(AccountHelpActivity.createIntent(this))
                        }

                        UiConfirmationScreenInteraction.Home -> {
                            goTo(HomeActivity.createIntent(this))
                            finish()
                        }

                        UiConfirmationScreenInteraction.Login -> {
                            tagManager.tagEvent(
                                getString(string.interaction_create_account_activate),
                                getString(string.event_label_succes),
                            )
                            launchSignInFragment()
                        }

                        UiConfirmationScreenInteraction.OpenEmailInbox -> {
                            openEmailsApps()
                        }

                        UiConfirmationScreenInteraction.RetryActivation -> {
                            tagManager.tagEvent(
                                getString(string.interaction_create_account_activate),
                                getString(string.event_label_fail),
                            )
                            viewModel.activateEmail(token)
                        }

                        UiConfirmationScreenInteraction.GoShop -> {
                            goTo(ProductUniversesActivity.createIntent(this))
                            finish()
                        }

                        UiConfirmationScreenInteraction.GoFAQ -> {
                            goTo(AccountFAQActivity.createIntent(this))
                        }
                    }
                }
            }
        }
        handleIntent(intent)
        collectEvents()
    }

    private fun collectEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        is EmailActivationViewModel.SingleEvent.EmailActivationFailure -> {
                            step = when (it.throwable) {
                                is EmailAlreadyActivatedException ->
                                    AccountAlreadyActivatedErrorCase

                                else -> OtherErrorCase
                            }
                        }

                        EmailActivationViewModel.SingleEvent.EmailActivationSuccess -> {
                            setSuccessScreen()
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (step is FirstStep) {
            tagManager.sendSignupSuccessFromAccountCompletion()
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        setResult(Activity.RESULT_OK)
        handleBack()
    }

    override fun sendScreenTag() {
        stateName?.let {
            tagManager.tagScreenView(it)
        }
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG,
        )
    }

    override fun onBackPressed() {
        setResult(Activity.RESULT_OK)
        handleBack()
    }

    private fun launchActivation() {
        viewModel.activateEmail(token)
    }

    private fun manageErrorCase(errorCase: LoyaltyErrorCase): ErrorSection {
        val errorTitle = getString(
            if (errorCase is LoyaltyErrorCase.CardLinking) {
                string.confirmation_screen_card_linking_error_title
            } else {
                string.confirmation_screen_card_creation_error_title
            },
        )
        var errorInteraction: UiConfirmationScreenInteraction? = null
        var errorDescription: String? = null
        var errorAnnotatedDescription: AnnotatedString? = null
        when (errorCase.errorCode) {
            LoyaltyException.Type.CARD_RESILATED -> {
                errorInteraction = UiConfirmationScreenInteraction.GoToSav
                errorAnnotatedDescription = getString(
                    string.confirmation_screen_card_resiliated_description,
                ).generateTextWithLink(
                    getString(string.confirmation_screen_sav_link),
                )
            }

            LoyaltyException.Type.BAD_MATCHING -> {
                errorInteraction = UiConfirmationScreenInteraction.GoToSav
                errorAnnotatedDescription = getString(
                    string.confirmation_screen_invalid_user_info_description,
                ).generateTextWithLink(
                    getString(string.confirmation_screen_sav_link),
                )
            }

            LoyaltyException.Type.CARD_INVALID -> {
                errorInteraction = UiConfirmationScreenInteraction.GoToSav
                errorAnnotatedDescription = getString(
                    string.confirmation_screen_invalid_card_number_description,
                ).generateTextWithLink(
                    getString(string.confirmation_screen_sav_link),
                )
            }

            LoyaltyException.Type.CARD_OUTDATED -> {
                errorDescription = getString(string.confirmation_screen_card_outdated_description)
            }

            LoyaltyException.Type.UNKNOWN_ERROR,
            LoyaltyException.Type.LOYALTY_CLOSED_STORE,
            LoyaltyException.Type.INVALID_CARD_STATUS,
            LoyaltyException.Type.BIN_INVALID,
            -> {
                errorDescription = getString(
                    string.confirmation_screen_card_unknown_error_description,
                )
            }

            LoyaltyException.Type.LOYALTY_CARD_ALREADY_ASSOCIATED -> {
                errorDescription = getString(
                    string.confirmation_screen_card_already_used_description,
                )
            }

            null -> {}
        }
        return ErrorSection(
            title = errorTitle,
            message = errorDescription,
            annotatedMessage = errorAnnotatedDescription,
            interaction = errorInteraction,
        )
    }

    private fun setSuccessScreen() {
        val uiTemplate = UiTemplate(
            title = getString(string.email_activation_header_sucess),
            descriptionSection = DescriptionSection(
                message = getString(string.email_activation_body_sucess),
            ),
            primaryButton = UiButton(
                title = getString(string.confirmation_screen_signup),
                interaction = UiConfirmationScreenInteraction.Login,
            ),
            secondaryButton = UiButton(
                title = getString(string.confirmation_screen_go_home),
                interaction = UiConfirmationScreenInteraction.Home,
            ),
        )
        viewModel.updateStateWithTemplate(uiTemplate)
    }

    @Suppress("LongMethod")
    private fun generateFirstStepUi() {
        val errorSection = viewModel.errorCase?.let {
            manageErrorCase(it)
        }
        val isSocialAccountFlow = viewModel.errorCase?.isSocialAccountFlow == true
        val uiTemplate = when {
            isSocialAccountFlow -> {
                UiTemplate(
                    title = getString(
                        string.confirmation_screen_without_activation_title_with_error,
                    ),
                    primaryButton = UiButton(
                        title = getString(string.confirmation_screen_begin_shopping),
                        interaction = UiConfirmationScreenInteraction.GoShop,
                    ),
                    errorSection = errorSection,
                )
            }

            FeatureFlippingConfig.isDeleteActivationMailStepEnabled() -> {
                UiTemplate(
                    title = getString(
                        if (errorSection != null) {
                            string.confirmation_screen_without_activation_title_with_error
                        } else {
                            string.confirmation_screen_without_activation_title
                        },
                    ),
                    descriptionSection = DescriptionSection(
                        annotatedMessage = getString(
                            string.confirmation_screen_creation_success_with_FAQ,
                            viewModel.email,
                        ).generateTextWithLink(
                            link = viewModel.email ?: "",
                            color = ItmColors.shadeBlack90,
                        ),
                        interaction = UiConfirmationScreenInteraction.GoFAQ,
                    ),
                    primaryButton = UiButton(
                        title = getString(string.confirmation_screen_signup),
                        interaction = UiConfirmationScreenInteraction.Login,
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home,
                    ),
                    errorSection = errorSection,
                )
            }

            else -> {
                UiTemplate(
                    title =
                    getString(string.confirmation_screen_creation_success_with_activation_title),
                    descriptionSection = DescriptionSection(
                        annotatedMessage = buildAnnotatedString {
                            val email = viewModel.email ?: ""
                            val text = getString(
                                string.confirmation_screen_creation_success_with_activation_body,
                                email,
                            )
                            append(text)
                            addStyle(
                                SpanStyle(
                                    fontFamily = opensansFont,
                                    fontWeight = FontWeight.Bold,
                                ),
                                start = text.indexOf(email),
                                end = text.indexOf(email) + email.length,
                            )
                        },
                    ),
                    primaryButton = UiButton(
                        title = getString(string.common_continue),
                        interaction = UiConfirmationScreenInteraction.OpenEmailInbox,
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home,
                    ),
                    indicationMessage = getString(string.confirmation_screen_cookies_text),
                    errorSection = errorSection,
                )
            }
        }
        viewModel.updateStateWithTemplate(uiTemplate)
        stateName = SCREEN_EVENT_CONFIRMATION
        showAutoFillConfirmation()
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            viewModel.email?.let { emailExtra ->
                EmailActivationManager.isUserHasValidateFormActivation = true
                step = FirstStep
            } ?: run {
                it.data?.lastPathSegment?.let { intentToken ->
                    token = intentToken
                    step = SecondStep
                }
            }
        }
    }
}

sealed class Step {
    object FirstStep : Step()
    object SecondStep : Step()
    object AccountAlreadyActivatedErrorCase : Step()
    object OtherErrorCase : Step()
}

@Keep
@Parcelize
sealed class LoyaltyErrorCase(
    open val errorCode: LoyaltyException.Type?,
    open val isSocialAccountFlow: Boolean,
) : Parcelable {
    @Keep
    data class CardCreation(
        override val errorCode: LoyaltyException.Type? = null,
        override val isSocialAccountFlow: Boolean = false,
    ) : LoyaltyErrorCase(errorCode, isSocialAccountFlow)

    @Keep
    data class CardLinking(
        override val errorCode: LoyaltyException.Type? = null,
        override val isSocialAccountFlow: Boolean = false,
    ) : LoyaltyErrorCase(errorCode, isSocialAccountFlow)
}
