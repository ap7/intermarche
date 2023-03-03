package com.intermarche.moninter.ui.account.management.offline

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment

class OfflineScreenActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose),
    SignInDialog.Callbacks,
    OfflineScreenActionDelegate by OfflineScreenActionDelegateImpl() {

    companion object {
        const val LOGIN_PROVIDER_KEY = "LOGIN_PROVIDER_KEY"
        fun createIntent(source: Activity) = source.intentFor<OfflineScreenActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).apply {
            setContent {
                OfflineScreenCompose(onUserAction = {
                    handleActions(this@OfflineScreenActivity, it)
                })
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        setResult(
            RESULT_OK,
            Intent().apply {
                putExtra(LOGIN_PROVIDER_KEY, loginProvider)
            }
        )
        finish()
    }

    override fun onSignInFailure() {
        setResult(RESULT_CANCELED)
        finish()
    }
}

interface OfflineScreenActionDelegate {
    fun handleActions(
        activity: FragmentActivity,
        offlineScreenAction: OfflineScreenActions,
        isFromCart: Boolean = false
    )
}

class OfflineScreenActionDelegateImpl : OfflineScreenActionDelegate {
    override fun handleActions(
        activity: FragmentActivity,
        offlineScreenAction: OfflineScreenActions,
        isFromCart: Boolean
    ) {
        when (offlineScreenAction) {
            OfflineScreenActions.ConnectWithEmail -> {
                activity.launchSignInFragment()
            }
            OfflineScreenActions.ConnectWithGoogle -> {
                activity.launchSignInFragment(withGoogle = true)
            }
            OfflineScreenActions.CreateAccount -> {
                if (isFromCart) {
                    activity.goTo(
                        CheckoutSignUpCredentialsActivity.createIntent(activity)
                    )
                } else activity.goTo(
                    SignUpCredentialsActivity.createIntent(
                        activity
                    )
                )
            }
        }
    }
}
