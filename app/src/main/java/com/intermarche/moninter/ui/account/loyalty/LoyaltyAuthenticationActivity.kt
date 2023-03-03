package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment

class LoyaltyAuthenticationActivity :
    NavigableActivity(R.layout.loyalty_authentication_activity, Type.LOYALTY),
    SignInDialog.Callbacks {

    // ================================================
    // Companion object
    // ================================================

    companion object {
        const val USER_WANTS_NEW_CARD = "user_wants_new_card"
        const val USER_SINGIN_SUCCESS_CODE = 6
        const val CREDENTIAL_REQUEST_CODE = 5
        fun createIntent(source: Activity, userWantsNewCard: Boolean = false) =
            source.intentFor<LoyaltyAuthenticationActivity>().apply {
                putExtra(USER_WANTS_NEW_CARD, userWantsNewCard)
            }
    }

    // ================================================
    // Fields
    // ================================================

    private val signUpImage by bindView<ImageView>(R.id.sign_up_image)
    private val singInButton by bindView<Button>(R.id.sign_in_button)
    private val registerButton by bindView<Button>(R.id.sign_up_button)
    private val signUpDescText by bindView<TextView>(R.id.sign_up_description)
    private val goToHelpButton by bindView<Button>(R.id.sign_in_go_to_help_button)

    private var userWantsNewCard: Boolean = false
    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        userWantsNewCard = intent?.getBooleanExtra(USER_WANTS_NEW_CARD, false) ?: false
        initViews()
    }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        signUpImage.setImageDrawable(getDrawable(R.drawable.img_loyalty))
        signUpDescText.wording = getString(R.string.loyalty_signup_desc)
        singInButton.setOnClickListener {
            launchSignInFragment()
        }

        registerButton.setOnClickListener {
            goTo(
                SignUpCredentialsActivity.createIntent(this, isFromLoyalty = true),
                CREDENTIAL_REQUEST_CODE
            )
        }
        if (!FeatureFlippingConfig.isGlobalHelpCenterEnabled()) {
            goToHelpButton.go()
        } else {
            goToHelpButton.setOnClickListener {
                goTo(AccountHelpActivity.createIntent(this, true))
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREDENTIAL_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            returnToLoyaltyActivity(data ?: Intent())
        }
    }

    private fun returnToLoyaltyActivity(intent: Intent = Intent(), code: Int = Activity.RESULT_OK) {
        setResult(code, intent)
        finish()
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        tagManager.sendSignInSuccess()
        returnToLoyaltyActivity(code = USER_SINGIN_SUCCESS_CODE)
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }
}
