package com.intermarche.moninter.ui.welcome

import android.app.Activity
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.ComposeView
import com.batch.android.Batch
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActivity
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActivity.Companion.LOGIN_FAILURE_KEY
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment

class WelcomeActivity :
    BaseActivity(R.layout.generic_compose_view),
    SignInDialog.Callbacks {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<WelcomeActivity>()
    }

    // ================================================
    // Fields
    // ================================================
    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) { result ->
            result?.let {
                goHomeAndFinish()
            }
        }

    private val offlineScreenActivityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> {
                    it.data?.parcelable<LoginProvider>(
                        OfflineScreenActivity.LOGIN_PROVIDER_KEY,
                    )?.let { provider ->
                        onSignInSuccess(provider)
                    } ?: onSignInSuccess(LoginProvider.ITM())
                }

                RESULT_CANCELED -> {
                    if (it.data?.hasExtra(LOGIN_FAILURE_KEY) == true) {
                        onSignInFailure()
                    }
                }

                else -> Unit
            }
        }
    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signInComponent().inject(this)

        Batch.Push.requestNotificationPermission(this)
        findViewById<ComposeView>(R.id.compose_view).setContent {
            WelcomeScreenCompose(
                onSearchClick = {
                    tagManager.tagInteractionLoginOrPdvSelection(false)
                    storeLocatorActivityResultLauncher.launch(
                        StoreLocatorLauncherParams(
                            StoreType.DRIVE,
                        ),
                    )
                },
                onLoginClick = {
                    tagManager.tagInteractionLoginOrPdvSelection(true)
                    if (FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                        FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
                    ) {
                        offlineScreenActivityResultLauncher.launch(
                            OfflineScreenActivity.createIntent(this),
                        )
                    } else {
                        launchSignInFragment()
                    }
                },
            )
        }
    }

    // ================================================
    // Private
    // ================================================
    private fun goHomeAndFinish(showAccountCreationSnackbar: Boolean = false) {
        goTo(
            HomeActivity.createIntent(
                this,
                showAccountCreationConfirmation = showAccountCreationSnackbar,
            ),
        )
        finish()
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================
    override fun onSignInSuccess(loginProvider: LoginProvider) {
        tagManager.sendSignInSuccess()
        when (loginProvider) {
            is LoginProvider.Google -> goHomeAndFinish(
                showAccountCreationSnackbar = loginProvider.isAccountIncompleteCompletion,
            )

            is LoginProvider.Apple -> goHomeAndFinish(
                showAccountCreationSnackbar = loginProvider.isAccountIncompleteCompletion,
            )

            is LoginProvider.ITM -> goHomeAndFinish()
        }
    }

    override fun onSignInFailure() {
        displaySnackbar(
            messageRes = R.string.signin_email_error_dialog_unknown_msg,
            duration = Snackbar.LENGTH_LONG,
        )
    }
}
