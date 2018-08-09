package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import javax.inject.Inject


class LoyaltyAuthenticationActivity : NavigableActivity(R.layout.authentication, Type.LOYALTY), SignInDialog.Callbacks {

    //================================================
    // Companion object
    //================================================

    companion object {
        fun createIntent(source: Activity) = source.intentFor<LoyaltyAuthenticationActivity>()
    }

    //================================================
    // Fields
    //================================================
    //TODO no tags are sent from here, useless dependency
    @Inject override lateinit var tagManager: TagManager

    /**
     * Refactor on [LoyaltyActivity] to handle it's own signed-in/signed-out state
     * made setting result useless as the activity is not started for result anymore
     *
     * TODO Check whether the need to notify store updates is still needed and do it if it's not done elsewhere
     *
     * @Inject lateinit var viewModel: AccountAuthenticationViewModel
     *
     */


    private val singInButton by bindView<Button>(R.id.sign_in_button)
    private val registerButton by bindView<Button>(R.id.sign_up_button)
    private val signUpDescText by bindView<TextView>(R.id.sign_up_description)
    private val signInDescText by bindView<TextView>(R.id.sign_in_description)

    //================================================
    // Lifecycle
    //================================================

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
        singInButton.setOnClickListener {
            launchSignInFragment()
        }
        registerButton.setOnClickListener {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        }
    }

    private fun notifySuccessfulSignInAndFinish() {
        /**
         * Refactor on [LoyaltyActivity] to handle it's own signed-in/signed-out state
         * made setting result useless as the activity is not started for result anymore
         *
         * TODO Check whether the need to notify store updates is still needed and do it if it's not done elsewhere
         *
         * setResult(RESULT_OK, Intent().apply { putExtra(NEED_STORE_UPDATED_NOTIFICATION, viewModel.storeUpdated) })
         *
         */

        goTo(LoyaltyActivity.createIntent(this))
        finish()
    }

    //================================================
    // SignInFragment Callbacks
    //================================================

    override fun onSignInSuccess() {
        notifySuccessfulSignInAndFinish()
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }
}
