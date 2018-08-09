package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationTouchTag
import com.intermarche.moninter.tools.analytics.sendAccountAuthenticationViewTag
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


class AccountAuthenticationActivity : NavigableActivity(R.layout.authentication, Type.ACCOUNT), SignInDialog.Callbacks {

    //================================================
    // Companion object
    //================================================

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountAuthenticationActivity>()
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var viewModel: AccountAuthenticationViewModel
    @Inject override lateinit var tagManager: TagManager

    private val signInButton by bindView<Button>(R.id.sign_in_button)
    private val signUpButton by bindView<Button>(R.id.sign_up_button)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        initViews()
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountAuthenticationViewTag()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.authentication_account_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.authentication_beta -> goTo(AccountBetaActivity.createIntent(this))
        }
        return super.onOptionsItemSelected(item)
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        signInButton.setOnClickListener {
            tagManager.sendAccountAuthenticationTouchTag()
            launchSignInFragment()
        }
        signUpButton.setOnClickListener { goTo(SignUpCredentialsActivity.createIntent(this)) }
    }

    //================================================
    // SignInFragment Callbacks
    //================================================

    override fun onSignInSuccess() {
        goTo(AccountActivity.createIntent(this))
        finish()
    }

    override fun onSignInFailure() {
        displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }
}