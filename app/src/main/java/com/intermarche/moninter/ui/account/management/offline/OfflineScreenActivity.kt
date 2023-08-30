package com.intermarche.moninter.ui.account.management.offline

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpCredentialsActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocFlowType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.launchSignInFragment
import kotlinx.coroutines.launch
import javax.inject.Inject

class OfflineScreenActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose),
    SignInDialog.Callbacks,
    OfflineScreenActionDelegate by OfflineScreenActionDelegateImpl() {

    companion object {
        const val LOGIN_PROVIDER_KEY = "LOGIN_PROVIDER_KEY"
        const val LOGIN_FAILURE_KEY = "LOGIN_FAILURE_KEY"
        fun createIntent(source: Activity, intentAfterAuthentication: Intent? = null) =
            source.intentFor<OfflineScreenActivity>().apply {
                intentAfterAuthentication?.let {
                    putExtra(
                        AuthenticationActivity.INTENT_AFTER_AUTHENTICATION,
                        intentAfterAuthentication,
                    )
                }
            }
    }

    private val storeLocLauncher = registerForActivityResult(StoreLocatorActivityResultContract()) {
        it?.let {
            handleActions(
                this@OfflineScreenActivity,
                OfflineScreenActions.CreateAccount,
                isFreshVisitor = true,
                tagManager = tagManager,
            )
        }
    }

    @Inject
    lateinit var factory: OfflineScreenViewModelFactory
    private val viewModel by viewModels<OfflineScreenViewModel> { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        findViewById<ComposeView>(R.id.generic_compose_view).apply {
            setContent {
                OfflineScreenCompose(
                    providers = listOf(
                        LoginProvider.Google(),
                        LoginProvider.Apple(),
                        LoginProvider.ITM(),
                    ).filter { it.isActivated },
                    onUserAction = { action ->
                        if (action is OfflineScreenActions.CreateAccount) {
                            lifecycleScope.launch {
                                val isFreshVisitor = viewModel.isFreshVisitor()
                                if (isFreshVisitor) {
                                    storeLocLauncher.launch(
                                        StoreLocatorLauncherParams(
                                            StoreType.DRIVE,
                                            flowType = StoreLocFlowType.ACCOUNT_CREATION,
                                        ),
                                    )
                                } else {
                                    handleActions(
                                        this@OfflineScreenActivity,
                                        action,
                                        tagManager = tagManager,
                                    )
                                }
                            }
                        } else {
                            handleActions(
                                this@OfflineScreenActivity,
                                action,
                                tagManager = tagManager,
                            )
                        }
                    },
                )
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun onSignInSuccess(loginProvider: LoginProvider) {
        intent?.parcelable<Intent>(AuthenticationActivity.INTENT_AFTER_AUTHENTICATION)?.let {
            goTo(it)
        } ?: setResult(
            RESULT_OK,
            Intent().apply {
                putExtra(LOGIN_PROVIDER_KEY, loginProvider)
            },
        )
        finish()
    }

    override fun onSignInFailure() {
        setResult(
            RESULT_CANCELED,
            Intent().putExtra(
                LOGIN_FAILURE_KEY,
                LOGIN_FAILURE_KEY,
            ),
        )
        finish()
    }
}

interface OfflineScreenActionDelegate {
    fun handleActions(
        activity: FragmentActivity,
        offlineScreenAction: OfflineScreenActions,
        isFromCart: Boolean = false,
        isFreshVisitor: Boolean = false,
        tagManager: TagManager,
    )
}

class OfflineScreenActionDelegateImpl : OfflineScreenActionDelegate {
    override fun handleActions(
        activity: FragmentActivity,
        offlineScreenAction: OfflineScreenActions,
        isFromCart: Boolean,
        isFreshVisitor: Boolean,
        tagManager: TagManager,
    ) {
        when (offlineScreenAction) {
            OfflineScreenActions.ConnectWithEmail -> {
                tagManager.tagInteractionSignInWithProvider(LoginProvider.ITM().trackingLabel)
                activity.launchSignInFragment()
            }

            OfflineScreenActions.ConnectWithGoogle -> {
                tagManager.tagInteractionSignInWithProvider(LoginProvider.Google().trackingLabel)
                activity.launchSignInFragment(provider = LoginProvider.Google())
            }

            OfflineScreenActions.CreateAccount -> {
                if (isFromCart) {
                    activity.goTo(
                        CheckoutSignUpCredentialsActivity.createIntent(activity),
                    )
                } else {
                    activity.goTo(
                        SignUpCredentialsActivity.createIntent(
                            activity,
                            isFirstStartup = isFreshVisitor,
                        ),
                    )
                }
            }

            OfflineScreenActions.ConnectWithApple -> {
                tagManager.tagInteractionSignInWithProvider(LoginProvider.Apple().trackingLabel)
                activity.launchSignInFragment(provider = LoginProvider.Apple())
            }
        }
    }
}
