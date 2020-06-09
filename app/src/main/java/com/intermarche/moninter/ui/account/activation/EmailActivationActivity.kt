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
import com.intermarche.moninter.data.network.account.activation.EmailAlreadyActivatedException
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.LOYALTY_SUCCESS_ACCOUNT_CREATION_CARD_ATTACH_MESSAGE
import com.intermarche.moninter.ui.account.activation.Step.AccountAlreadyActivatedErrorCase
import com.intermarche.moninter.ui.account.activation.Step.FirstStep
import com.intermarche.moninter.ui.account.activation.Step.OtherErrorCase
import com.intermarche.moninter.ui.account.activation.Step.SecondStep
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.email_activation_activity.*
import javax.inject.Inject
import kotlin.properties.Delegates

class EmailActivationActivity : BaseActivity(R.layout.email_activation_activity), SignInDialog.Callbacks {

    companion object {
        const val EMAIL_EXTRAT = "newEmail"
        private const val IS_LS_FLOW_KEY = "isLsFlow"
        fun createFirstStepIntent(source: Activity, email: String, isLsFLowWithCreation: Boolean = false): Intent {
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

    @Inject lateinit var viewModel: EmailActivationViewModel

    private var stateName: String? = null
    var email: String = ""
    var token: String = ""
    val compositeDisposable = CompositeDisposable()
    var isLsFLowWithCreation: Boolean = false

    private var step by Delegates.observable<Step>(FirstStep) { _, _, newValue ->
        when (newValue) {
            is FirstStep -> {
                setTitle(R.string.email_activation_activity_lablel_step_1)
                image.setImageResource(R.drawable.img_mail_step_1)
                header.setText(R.string.signup_success_header)
                body.wording = if (isLsFLowWithCreation) WordingServiceImp.getStringByName(LOYALTY_SUCCESS_ACCOUNT_CREATION_CARD_ATTACH_MESSAGE).format(email).toHtmlSpanned() else getString(R.string.signup_success_body, email).toHtmlSpanned()
                principal_action.eventName = null
                principal_action.eventLabel = null
                with(principal_action) {
                    setText(R.string.go_to_mail_button_label)
                    setOnClickListener(showEmailClients)
                }
                stateName = SCREEN_EVENT_CONFIRMATION
            }

            is SecondStep -> {
                launchActivation()
            }

            is AccountAlreadyActivatedErrorCase -> {
                image.setImageResource(R.drawable.img_mail_step_2)
                header.setText(R.string.email_activation_header_account_already_activated)
                body.text = getString(R.string.email_activation_body_already_activated)
                principal_action.eventName = getString(string.interaction_create_account_activate)
                principal_action.eventLabel = getString(string.event_label_succes)
                with(principal_action) {
                    setText(R.string.email_acitvation_siginup)
                    setOnClickListener(connectAction)
                }
                stateName = SCREEN_EVENT_ALREADY_ACTIVATED
            }

            is OtherErrorCase -> {
                image.setImageResource(R.drawable.img_error_email)
                setTitle(R.string.email_activation_activity_lablel_error)
                header.wording = getString(R.string.email_activation_error_header)
                body.wording = getString(R.string.email_activation_error_body)
                principal_action.eventName = getString(string.interaction_create_account_activate)
                principal_action.eventLabel = getString(string.event_label_succes)
                with(principal_action) {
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
        later.setOnClickListener {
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


    override fun onSignInSuccess() {
        reloadDataLayer()
        setResult(Activity.RESULT_OK)
        handleBack()
    }

    override fun sendScreenTag() {
        stateName?.let {
            tagManager.tagScreenView(this, it)
        }
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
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
        launchSignInFragment()
    }
    private val showEmailClients = OnClickListener {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_APP_EMAIL)
        startActivity(Intent.createChooser(intent, getString(string.chose_email_client)))
    }

    private val retryActivation = OnClickListener {
        launchActivation()
    }

    private fun launchActivation() {
        progress.show()
        root.go()
        compositeDisposable += viewModel.activateEmail(token)
                .subscribe(
                        {
                            setSuccessScreen()
                            root.show(true)
                            progress.go(true)
                        }, {
                            step = when (it) {
                                is EmailAlreadyActivatedException -> AccountAlreadyActivatedErrorCase
                                else -> OtherErrorCase
                            }
                            progress.go(true)
                            root.show(true)
                        })
    }

    private fun setSuccessScreen() {
        setTitle(R.string.email_activation_activity_lablel_step_2)
        image.setImageResource(R.drawable.img_mail_step_2)
        header.setText(R.string.email_activation_header_sucess)
        body.wording = getString(R.string.email_activation_body_sucess)
        with(principal_action) {
            setText(R.string.email_acitvation_siginup)
            setOnClickListener(connectAction)
        }
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            if (it.hasExtra(EMAIL_EXTRAT)) {
                email = it.getStringExtra(EMAIL_EXTRAT)
                isLsFLowWithCreation = it.getBooleanExtra(IS_LS_FLOW_KEY, false)
                body.wording = getString(R.string.signup_success_body, email)
                EmailActivationManager.isUserHasValidateFormActivation = true
                step = FirstStep
            } else {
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
