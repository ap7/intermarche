package com.intermarche.moninter.ui.account.resetPassword

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment

class NewPasswordConfirmationActivity :
    BaseActivity(layoutId = R.layout.activity_new_password_confiramtion), SignInDialog.Callbacks {

    companion object {
        fun createIntent(source: Context): Intent {
            return Intent(source, NewPasswordConfirmationActivity::class.java)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        findViewById<Button>(R.id.principal_action).setOnClickListener {
            launchSignInFragment()
        }
        findViewById<Button>(R.id.later).setOnClickListener {
            goTo(HomeActivity.createIntentNewTask(this))
        }
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        goTo(HomeActivity.createIntentNewTask(this))
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG,
        )
    }
}
