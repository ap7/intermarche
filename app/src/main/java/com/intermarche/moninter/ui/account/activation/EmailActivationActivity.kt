package com.intermarche.moninter.ui.account.activation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_activation_email.*
import timber.log.Timber
import javax.inject.Inject
import kotlin.properties.Delegates

class EmailActivationActivity : BaseActivity(R.layout.activity_activation_email), SignInDialog.Callbacks {

    companion object {
        const val EMAIL_EXTRAT = "email"
        fun createFirstStepIntent(source: Activity, email: String): Intent {
            return source.intentFor<EmailActivationActivity>().putExtra(EMAIL_EXTRAT, email).addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT)
        }
    }

    @Inject
    lateinit var viewModel: EmailActivationViewModel
    var email: String = ""
    val compositeDisposable = CompositeDisposable()

    var step: Int by Delegates.observable(1) { _, _, newValue ->
        when (step) {
            1 -> {
                setTitle(R.string.email_activation_activity_lablel_step_1)
                image.setImageResource(R.drawable.img_mail_step_1)
                header.setText(R.string.signup_success_header)
                body.text = getString(R.string.signup_success_body, email)
                principal_action.setText(R.string.go_to_mail_button_label)
                principal_action.setOnClickListener {
                    showEmailClients()
                }
            }

            2 -> {
                setTitle(R.string.email_activation_activity_lablel_step_2)
                image.setImageResource(R.drawable.img_mail_step_2)
                header.setText(R.string.email_activation_header_sucess)
                body.text = getString(R.string.email_activation_body_sucess)
                principal_action.setText(R.string.email_acitvation_siginup)
                principal_action.setOnClickListener {
                    connectAction()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        handleIntent(intent)
        later.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            handleBack()
        }

    }


    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }


    override fun onSignInSuccess() {
        setResult(Activity.RESULT_OK)
        handleBack()
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }

    override fun onBackPressed() {
        setResult(Activity.RESULT_CANCELED)
        handleBack()
    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.dispose()
    }

    private fun handleBack() {
        if (isTaskRoot) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            finish()
        }
    }

    private val connectAction = {
        launchSignInFragment()
    }
    private val showEmailClients = {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_APP_EMAIL)
        startActivity(Intent.createChooser(intent, "Choisir un client mail"))
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            if (it.hasExtra(EMAIL_EXTRAT)) {
                email = it.getStringExtra(EMAIL_EXTRAT)
                body.setText(getString(R.string.signup_success_body, email))
                step = 1

            } else {
                it.data?.lastPathSegment?.let { token ->
                    step = 2
                    progress.show()
                    root.go()
                    compositeDisposable.add(
                            viewModel.activateEmail(token)
                                    .subscribe(
                                            {
                                                root.show(true)
                                                progress.go(true)
                                            }, {
                                                progress.go(true)
                                                Timber.e(it.toString())
                                            }))
                }
            }
        }

    }


}
