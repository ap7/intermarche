package com.intermarche.moninter.ui.checkout.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegate
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegateImpl
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActions
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenCompose
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpCredentialsActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject
import timber.log.Timber

class AuthenticationActivity :
    BaseActivity(R.layout.account_not_connected_fragment),
    SignInDialog.Callbacks,
    OfflineScreenActionDelegate by OfflineScreenActionDelegateImpl() {

    // ================================================
    // Companion object
    // ================================================

    companion object {

        const val NEED_CART_CHANGED_NOTIFICATION = "NEED_CART_CONTENT_CHANGED_NOTIFICATION"
        const val NEED_STORE_CHANGED = "NEED_STORE_CHANGED"
        const val INTENT_AFTER_AUTHENTICATION = "INTENT_AFTER_AUTHENTICATION"
        fun createIntent(source: Activity, intentAfterAuthentication: Intent? = null) =
            source.intentFor<AuthenticationActivity>().apply {
                intentAfterAuthentication?.let {
                    putExtra(INTENT_AFTER_AUTHENTICATION, intentAfterAuthentication)
                }
            }
    }

    // ================================================
    // Fields
    // ================================================

    private val composeContainer by bindView<ComposeView>(R.id.account_not_connected_compose)
    private val legacyContainer by bindView<LinearLayout>(R.id.account_not_connected_container)
    private val signInButton by bindView<Button>(R.id.sign_in_button)
    private val signUpButton by bindView<Button>(R.id.sign_up_button)
    private val signUpDescription by bindView<TextView>(R.id.sign_up_description)
    private val toolbarVisibility by bindView<AppBarLayout>(R.id.account_not_connected_toolbar)
    private val goToHelpButton by bindView<Button>(R.id.sign_in_go_to_help_button)

    @Inject
    lateinit var factory: CheckoutAuthenticationViewModelFactory
    private val viewModel by viewModels<CheckoutAuthenticationViewModel> { factory }

    var disposables = CompositeDisposable()

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)
        // Toolbar
        toolbarVisibility.show()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initViews()
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }

    override fun onSupportNavigateUp() = finish().let { true }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        if (FeatureFlippingConfig.isSocialLoginEnabled()) {
            composeContainer.show()
            legacyContainer.go()
            composeContainer.setContent {
                OfflineScreenCompose(onUserAction = {
                    handleActions(this, it, isFromCart = true)
                    if (it is OfflineScreenActions.CreateAccount) {
                        finish()
                    }
                })
            }
        } else {
            legacyContainer.show()
            composeContainer.go()
            signUpDescription.setText(R.string.checkout_authentication_sign_up_description)
            signInButton.setOnClickListener {
                launchSignInFragment()
            }
            signUpButton.setOnClickListener {
                goTo(CheckoutSignUpCredentialsActivity.createIntent(this))
                finish()
            }
            goToHelpButton.setOnClickListener { goTo(AccountHelpActivity.createIntent(this, true)) }
        }
    }

    private fun checkForStoreAndCartUpdates() {
        disposables += viewModel.observeShopOrCartUpdates()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ (hasCartChanged, hasStoreChanged) ->
                finishAfterSuccessfulSignIn(hasCartChanged, hasStoreChanged)
            }, {
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.observeShopOrCartUpdates()"
                )
            })
    }

    private fun finishAfterSuccessfulSignIn(hasCartChanged: Boolean, hasStoreChanged: Boolean) {
        intent?.parcelable<Intent>(INTENT_AFTER_AUTHENTICATION)?.let {
            goTo(it)
            finish()
        } ?: let {
            setResult(
                RESULT_OK,
                Intent().apply {
                    putExtra(NEED_CART_CHANGED_NOTIFICATION, hasCartChanged)
                    putExtra(NEED_STORE_CHANGED, hasStoreChanged)
                }
            )
            finish()
        }
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        checkForStoreAndCartUpdates()
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG
        )
    }

    override fun onBackPressed() {
        // Since handleBack() checks for isTaskRoot(), we go back to Home screen instead of killing the app
        handleBack(intent = HomeActivity.createIntent(this))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> {
                super.onOptionsItemSelected(item)
            }
        }
    }
}
