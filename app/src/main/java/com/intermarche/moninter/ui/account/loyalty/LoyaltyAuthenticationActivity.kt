package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.AccountAuthenticationViewModel
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInActivity
import javax.inject.Inject


class LoyaltyAuthenticationActivity : NavigableActivity(R.layout.authentication, Type.LOYALTY) {

    //================================================
    // Companion object
    //================================================

    companion object {
        private const val AUTH_REQUEST_CODE = 150
        private const val LEGACY_SIGN_IN_REQUEST_CODE = 250
        const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"
        fun createIntent(source: Activity) = source.intentFor<LoyaltyAuthenticationActivity>()
    }

    //================================================
    // Fields
    //================================================
    @Inject override lateinit var tagManager: TagManager

    @Inject lateinit var viewModel: AccountAuthenticationViewModel

    private val loginButton by bindView<LoadingButton>(R.id.sign_in_button)
    private val registerButton by bindView<LoadingButton>(R.id.sign_up_button)
    private val signUpDescText by bindView<TextView>(R.id.sign_up_description)
    private val signInDescText by bindView<TextView>(R.id.sign_in_description)

    //================================================
    // Lifecycle
    //================================================

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        loginButton.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
                    finish()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            LEGACY_SIGN_IN_REQUEST_CODE -> if (resultCode == Activity.RESULT_OK) {
                setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
                finish()
            }

            else -> super.onActivityResult(requestCode, resultCode, data)

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        initViews()
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        signUpDescText.text = getString(R.string.loyalty_signup_desc)
        signInDescText.text = getString(R.string.loyalty_signin_desc)
        loginButton.setOnClickListener {
            loginButton.startAnimation()
            launchSignInActivity(AUTH_REQUEST_CODE, LEGACY_SIGN_IN_REQUEST_CODE)
        }
        registerButton.setOnClickListener {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        }
    }
}
