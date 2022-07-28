package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment

class LoyaltyAuthenticationLegacyActivity :
    NavigableActivity(R.layout.loyalty_authentication_activity, Type.LOYALTY),
    SignInDialog.Callbacks {

    // ================================================
    // Companion object
    // ================================================

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyAuthenticationActivity>()
    }

    // ================================================
    // Fields
    // ================================================

    private val signUpImage by bindView<ImageView>(R.id.sign_up_image)
    private val singInButton by bindView<Button>(R.id.sign_in_button)
    private val registerButton by bindView<Button>(R.id.sign_up_button)
    private val signUpDescText by bindView<TextView>(R.id.sign_up_description)
    private val signInDescText by bindView<TextView>(R.id.sign_in_description)

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        initViews()
    }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        signUpImage.setImageDrawable(getDrawable(R.drawable.img_loyalty))
        signUpDescText.wording = getString(R.string.loyalty_signup_desc)
        signInDescText.wording = getString(R.string.loyalty_signin_desc)
        singInButton.setOnClickListener {
            launchSignInFragment()
        }
        registerButton.setOnClickListener {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        }
    }

    private fun notifySuccessfulSignInAndFinish() {
        goTo(AccountActivity.createIntent(this))
        finish()
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess() {
        reloadDataLayer()
        tagManager.sendSignInSuccess()
        notifySuccessfulSignInAndFinish()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }
}
