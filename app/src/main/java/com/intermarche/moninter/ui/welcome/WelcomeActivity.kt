package com.intermarche.moninter.ui.welcome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signin.SignInViewModel
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInActivity
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class WelcomeActivity : BaseActivity(R.layout.welcome_activity) {

    companion object {
        private const val AUTH_REQUEST_CODE = 150
        private const val LEGACY_SIGN_IN_REQUEST_CODE = 250
        private const val STORE_LOCATOR_REQUEST_CODE = 350
        fun createIntent(source: Activity) = source.intentFor<WelcomeActivity>()
    }

    //================================================
    // Fields
    //================================================

    private val startShoppingButton by bindView<Button>(R.id.welcome_store_button)
    private val signInButton by bindView<LoadingButton>(R.id.sign_in_button)

    private val disposable = CompositeDisposable()

    @Inject lateinit var userPreferences: LocalPreferences
    @Inject lateinit var viewModel: SignInViewModel
    @Inject lateinit var userLocalStoreRepository: UserLocalStoreRepository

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
            signInButton.startAnimation()
            launchSignInActivity(AUTH_REQUEST_CODE, LEGACY_SIGN_IN_REQUEST_CODE)
        }
        startShoppingButton.setOnClickListener { startShopping() }

        if (savedInstanceState == null && viewModel.shouldShowOnboarding()) goTo(OnboardingActivity.createIntent(this@WelcomeActivity))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        signInButton.revertAnimation()
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == RESULT_OK) {
                    goTo(HomeActivity.createIntent(this))
                    finish()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
                }
            LEGACY_SIGN_IN_REQUEST_CODE ->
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

        if (userLocalStoreRepository.hasLocalStore()) {
            goTo(SignUpCredentialsActivity.createIntent(this))
            finish()
        } else {
            goTo(StoreLocatorActivity.createIntent(this), STORE_LOCATOR_REQUEST_CODE)
        }
    }

}
