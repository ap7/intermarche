package com.intermarche.moninter.ui.welcome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signin.LegacySignInActivity
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class WelcomeActivity : BaseActivity(R.layout.welcome_activity) {

    companion object {
        fun createIntent(source: Activity): Intent {
            return source.intentFor<WelcomeActivity>()
        }
    }

    //================================================
    // Fields
    //================================================

    private val startShoppingButton by bindView<Button>(R.id.welcome_store_button)
    private val signInButton by bindView<LoadingButton>(R.id.sign_in_button)

    private val disposable = CompositeDisposable()

    @Inject lateinit var userPreferences: LocalPreferences
    @Inject lateinit var viewModel: SignInViewModel

    private val isItmConnectActivated = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.ITM_CONNECT)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signInComponent().inject(this)

        setSupportActionBar(findViewById(R.id.welcome_toolbar))
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowTitleEnabled(false)
        }

        signInButton.setOnClickListener {
            if (isItmConnectActivated) {
                ItmConnectActivity.start(this, AUTH_REQUEST_CODE)
            } else {
                LegacySignInActivity.start(this, intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title), R.string.signin_default_desc, OLD_SIGNIN_REQUEST_CODE)
            }
        }
        startShoppingButton.setOnClickListener { startShopping() }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == RESULT_OK) {
                    goTo(HomeActivity.createIntent(this))
                    finish()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }


            OLD_SIGNIN_REQUEST_CODE ->
                if (resultCode == RESULT_OK) {
                    goTo(SignUpCredentialsActivity.createIntent(this))
                }
            STORE_LOCATOR_REQUEST_CODE ->
                if (resultCode == RESULT_OK) {
                    goTo(HomeActivity.createIntent(this))
                    finish()
                }
            else -> super.onActivityResult(requestCode, resultCode, data)
        }
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
    }

    override fun onDestroy() {
        super.onDestroy()
        signInButton.dispose()
    }

    //================================================
    // Private
    //================================================

    private fun startShopping() {
        if (userPreferences.containsDriveStore()) {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        } else {
            StoreLocatorActivity.startForResult(this, STORE_LOCATOR_REQUEST_CODE)
        }
    }

}

const private val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
private const val AUTH_REQUEST_CODE = 150
private const val OLD_SIGNIN_REQUEST_CODE = 250
private const val STORE_LOCATOR_REQUEST_CODE = 350
