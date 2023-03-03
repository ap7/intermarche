package com.intermarche.moninter.ui.account.activation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View.OnClickListener
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_ALREADY_ACTIVATED
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_CONFIRMATION
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_SUCCESS
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.data.network.account.activation.EmailAlreadyActivatedException
import com.intermarche.moninter.databinding.EmailActivationActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.activation.Step.AccountAlreadyActivatedErrorCase
import com.intermarche.moninter.ui.account.activation.Step.FirstStep
import com.intermarche.moninter.ui.account.activation.Step.OtherErrorCase
import com.intermarche.moninter.ui.account.activation.Step.SecondStep
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.showAutoFillConfirmation
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import kotlin.properties.Delegates

class EmailActivationActivity :
    BaseActivity(R.layout.email_activation_activity),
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
    lateinit var viewModel: EmailActivationViewModel

    private var stateName: String? = null
    var email: String = ""
    var token: String = ""
    val compositeDisposable = CompositeDisposable()
    var isLsFLowWithCreation: Boolean = false

    private val bindings by bind<EmailActivationActivityBinding>(R.id.email_activation_activity)

    private var step by Delegates.observable<Step>(FirstStep) { _, _, newValue ->
        when (newValue) {
            is FirstStep -> {
                setTitle(R.string.email_activation_activity_lablel_step_1)
                bindings.image.setImageResource(R.drawable.img_mail_step_1)
                bindings.header.setText(R.string.signup_success_header)
                bindings.body.text = MonInterApplication.getStringI18N(
                    if (isLsFLowWithCreation) {
                        R.string.loyalty_success_account_creation_card_attach_message
                    } else R.string.signup_success_body,
                    email
                ).toHtmlSpanned()
                with(bindings.principalAction) {
                    setText(R.string.go_to_mail_button_label)
                    setOnClickListener(showEmailClients)
                }
                stateName = SCREEN_EVENT_CONFIRMATION
                showAutoFillConfirmation()
            }

            is SecondStep -> {
                launchActivation()
            }

            is AccountAlreadyActivatedErrorCase -> {
                bindings.image.setImageResource(R.drawable.img_mail_step_2)
                bindings.header.setText(R.string.email_activation_header_account_already_activated)
                bindings.body.text = getString(R.string.email_activation_body_already_activated)
                with(bindings.principalAction) {
                    setText(R.string.email_acitvation_siginup)
                    setOnClickListener(connectAction)
                }
                stateName = SCREEN_EVENT_ALREADY_ACTIVATED
            }

            is OtherErrorCase -> {
                bindings.image.setImageResource(R.drawable.img_error_email)
                setTitle(R.string.email_activation_activity_lablel_error)
                bindings.header.wording = getString(R.string.email_activation_error_header)
                bindings.body.wording = getString(R.string.email_activation_error_body)
                with(bindings.principalAction) {
                    setText(R.string.email_error_rety)
                    setOnClickListener(retryActivation)
                }
                stateName = SCREEN_EVENT_SUCCESS
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        handleIntent(intent)
        bindings.later.setOnClickListener {
            setResult(Activity.RESULT_OK)
            handleBack()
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

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.dispose()
    }

    private val connectAction = OnClickListener {
        tagManager.tagEvent(
            getString(string.interaction_create_account_activate),
            getString(string.event_label_succes)
        )
        launchSignInFragment()
    }
    private val showEmailClients = OnClickListener {
        openEmailsApps()
        onBackPressed()
    }

    private val retryActivation = OnClickListener {
        tagManager.tagEvent(
            getString(string.interaction_create_account_activate),
            getString(string.event_label_fail)
        )
        launchActivation()
    }

    private fun launchActivation() {
        bindings.progress.show()
        bindings.root.go()
        compositeDisposable += viewModel.activateEmail(token)
            .subscribe(
                {
                    setSuccessScreen()
                    bindings.root.show(true)
                    bindings.progress.go(true)
                },
                {
                    step = when (it) {
                        is EmailAlreadyActivatedException -> AccountAlreadyActivatedErrorCase
                        else -> OtherErrorCase
                    }
                    bindings.progress.go(true)
                    bindings.root.show(true)
                }
            )
    }

    private fun setSuccessScreen() {
        setTitle(R.string.email_activation_activity_lablel_step_2)
        bindings.image.setImageResource(R.drawable.img_mail_step_2)
        bindings.header.setText(R.string.email_activation_header_sucess)
        bindings.body.wording = getString(R.string.email_activation_body_sucess)
        with(bindings.principalAction) {
            setText(R.string.email_acitvation_siginup)
            setOnClickListener(connectAction)
        }
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            it.getStringExtra(EMAIL_EXTRAT)?.let { emailExtra ->
                email = emailExtra
                isLsFLowWithCreation = it.getBooleanExtra(IS_LS_FLOW_KEY, false)
                bindings.body.wording = getString(R.string.signup_success_body, email)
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
