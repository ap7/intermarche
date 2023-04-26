package com.intermarche.moninter.ui.account.activation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_ALREADY_ACTIVATED
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CONFIRMATION
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_SUCCESS
import com.intermarche.moninter.data.network.account.activation.EmailAlreadyActivatedException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.activation.Step.AccountAlreadyActivatedErrorCase
import com.intermarche.moninter.ui.account.activation.Step.FirstStep
import com.intermarche.moninter.ui.account.activation.Step.OtherErrorCase
import com.intermarche.moninter.ui.account.activation.Step.SecondStep
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.showAutoFillConfirmation
import javax.inject.Inject
import kotlin.properties.Delegates
import kotlinx.coroutines.launch

class EmailActivationActivity :
    BaseActivity(R.layout.generic_compose_view),
    SignInDialog.Callbacks {

    companion object {
        const val EMAIL_EXTRAT = "newEmail"
        private const val IS_LS_FLOW_KEY = "isLsFlow"
        fun createFirstStepIntent(
            source: Activity,
            email: String,
            isLsFLowWithCreation: Boolean = false
        ): Intent {
            return source.intentFor<EmailActivationActivity>().apply {
                putExtra(EMAIL_EXTRAT, email)
                putExtra(IS_LS_FLOW_KEY, isLsFLowWithCreation)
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
    var email: String = ""
    var token: String = ""
    private var isLsFLowWithCreation: Boolean = false

    private var step by Delegates.observable<Step>(FirstStep) { _, _, newValue ->
        when (newValue) {
            is FirstStep -> {
                val uiTemplate = if (FeatureFlippingConfig.isDeleteActivationMailStepEnabled())
                    UiTemplate(
                        title = getString(
                            string.confirmation_screen_creation_success_without_activation_title
                        ),
                        description = getString(
                            string.confirmation_screen_creation_success_without_activation_body
                        ),
                        primaryButton = UiButton(
                            title = getString(string.confirmation_screen_signup),
                            interaction = UiConfirmationScreenInteraction.Login
                        ),
                        secondaryButton = UiButton(
                            title = getString(string.confirmation_screen_go_home),
                            interaction = UiConfirmationScreenInteraction.Home
                        )
                    )
                else UiTemplate(
                    title =
                    getString(
                        string.confirmation_screen_creation_success_with_activation_title
                    ),
                    annotatedDescription = buildAnnotatedString {
                        val text = if (isLsFLowWithCreation)
                            getString(
                                string.loyalty_success_account_creation_card_attach_message, email
                            )
                        else getString(
                            string.confirmation_screen_creation_success_with_activation_body, email
                        )
                        append(text)
                        addStyle(
                            SpanStyle(
                                fontFamily = opensansFont,
                                fontWeight = FontWeight.Bold
                            ),
                            start = text.indexOf(email),
                            end = text.indexOf(email) + email.length
                        )
                    },
                    primaryButton = UiButton(
                        title = getString(string.common_continue),
                        interaction = UiConfirmationScreenInteraction.OpenEmailInbox
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home
                    ),
                    indicationMessage = getString(string.confirmation_screen_cookies_text)
                )
                viewModel.updateStateWithTemplate(uiTemplate)
                stateName = SCREEN_EVENT_CONFIRMATION
                showAutoFillConfirmation()
            }

            is SecondStep -> {
                launchActivation()
            }

            is AccountAlreadyActivatedErrorCase -> {
                val uiTemplate = UiTemplate(
                    title = getString(string.email_activation_header_account_already_activated),
                    description = getString(string.email_activation_body_already_activated),
                    primaryButton = UiButton(
                        title = getString(string.confirmation_screen_signup),
                        interaction = UiConfirmationScreenInteraction.Login
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home
                    )
                )
                stateName = SCREEN_EVENT_ALREADY_ACTIVATED
                viewModel.updateStateWithTemplate(uiTemplate)
            }

            is OtherErrorCase -> {
                val uiTemplate = UiTemplate(
                    title = getString(string.email_activation_error_header),
                    description = getString(string.email_activation_error_body),
                    primaryButton = UiButton(
                        title = getString(string.retry),
                        interaction = UiConfirmationScreenInteraction.RetryActivation
                    ),
                    secondaryButton = UiButton(
                        title = getString(string.confirmation_screen_go_home),
                        interaction = UiConfirmationScreenInteraction.Home
                    ),
                    indicationMessage = getString(string.confirmation_screen_cookies_text)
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
                    confirmationScreenUi = viewModel.uiState.collectAsState()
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
                                getString(string.event_label_succes)
                            )
                            launchSignInFragment()
                        }
                        UiConfirmationScreenInteraction.OpenEmailInbox -> {
                            openEmailsApps()
                        }
                        UiConfirmationScreenInteraction.RetryActivation -> {
                            tagManager.tagEvent(
                                getString(string.interaction_create_account_activate),
                                getString(string.event_label_fail)
                            )
                            viewModel.activateEmail(token)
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
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onBackPressed() {
        setResult(Activity.RESULT_OK)
        handleBack()
    }

    private fun launchActivation() {
        viewModel.activateEmail(token)
    }

    private fun setSuccessScreen() {
        val uiTemplate = UiTemplate(
            title = getString(string.email_activation_header_sucess),
            description = getString(string.email_activation_body_sucess),
            primaryButton = UiButton(
                title = getString(string.confirmation_screen_signup),
                interaction = UiConfirmationScreenInteraction.Login
            ),
            secondaryButton = UiButton(
                title = getString(string.confirmation_screen_go_home),
                interaction = UiConfirmationScreenInteraction.Home
            )
        )
        viewModel.updateStateWithTemplate(uiTemplate)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            it.getStringExtra(EMAIL_EXTRAT)?.let { emailExtra ->
                email = emailExtra
                isLsFLowWithCreation = it.getBooleanExtra(IS_LS_FLOW_KEY, false)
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
