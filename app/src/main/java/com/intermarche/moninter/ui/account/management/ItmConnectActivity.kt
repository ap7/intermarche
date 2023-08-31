package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectViewModel.SingleEvent.LaunchChromeCustomTabFromIntent
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity.Companion.FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class ItmConnectActivity : BaseActivity(R.layout.generic_compose_view) {

    // ===============================================
    // Companion object
    // ===============================================

    companion object {
        private const val AUTO_CLOSE_MODE = "AutoClose"
        const val LOGIN_PROVIDER_KEY = "LOGIN_PROVIDER_KEY"
        private fun createAutoCloseIntent(source: Activity) =
            source.intentFor<ItmConnectActivity>().apply {
                putExtra(AUTO_CLOSE_MODE, AUTO_CLOSE_MODE)
            }

        fun createIntent(source: Activity, provider: LoginProvider = LoginProvider.ITM()) =
            source.intentFor<ItmConnectActivity>().apply {
                putExtra(LOGIN_PROVIDER_KEY, provider)
            }
    }

    // ===============================================
    // Fields
    // ===============================================

    @Inject
    lateinit var factory: ItmConnectViewModelFactory
    private val viewModel by viewModels<ItmConnectViewModel> { factory }

    private val storeLocatorActivityResultLauncher =
        registerForActivityResult(StoreLocatorActivityResultContract()) {
            onRedirection(ItmConnectViewModel.SingleEvent.FinishWithSuccess)
        }

    private val accountIncompleteFlowResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> {
                    setResult(
                        RESULT_OK,
                        Intent()
                            .putExtra(
                                FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS,
                                FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS,
                            ),
                    )
                    finish()
                }

                else -> {
                    setResult(RESULT_CANCELED)
                    finish()
                }
            }
        }

    private val customTabResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.let {
                viewModel.handleItmConnectResponse(it)
            } ?: viewModel.showGlobalTechnicalError()
        } else {
            onRedirection(ItmConnectViewModel.SingleEvent.FinishWithCanceled)
        }
    }
    // ===============================================
    // Lifecycle
    // ===============================================

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        // autoClose to close customTab
        if (intent?.hasExtra(AUTO_CLOSE_MODE) == true) {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                val state = viewModel.state.collectAsStateWithLifecycle()
                ItmConnectScreen(
                    state = state.value,
                    onSelectOption = viewModel::onSelectOption,
                    onValidateLocalCartChoice = viewModel::onValidateLocalCartChoice,
                    onUserBlocked = {
                        lifecycleScope.launch {
                            val endSessionUrl = viewModel.getEndSessionUrl()
                            showCustomTabSignOut(endSessionUrl = endSessionUrl)
                            setResult(RESULT_CANCELED)
                        }
                    },
                )
            }
        }

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect(::onRedirection)
            }
        }

        viewModel.checkLocalCart()
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }

    override fun onSignOut() {
        super.onSignOut()
        goTo(createAutoCloseIntent(this))
    }

    override fun shouldAskForCartsMerging() {
        lifecycleScope.launch {
            viewModel.manageCarts()
        }
    }
// ================================================
// Private
// ================================================

    private fun onRedirection(redirection: ItmConnectViewModel.SingleEvent) {
        when (redirection) {
            is LaunchChromeCustomTabFromIntent -> customTabResultLauncher.launch(redirection.intent)
            is ItmConnectViewModel.SingleEvent.FinishWithSuccess -> {
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_signin_sign_in),
                    eventLabel = getString(R.string.event_label_succes),
                )
                setResult(RESULT_OK)
                finish()
            }

            is ItmConnectViewModel.SingleEvent.FinishWithFailure -> {
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_signin_sign_in),
                    eventLabel = getString(R.string.event_label_fail),
                )
                finish()
            }

            is ItmConnectViewModel.SingleEvent.FinishWithCanceled -> {
                setResult(RESULT_CANCELED)
                finish()
            }

            is ItmConnectViewModel.SingleEvent.GoToAccountIncompleteFlow -> {
                accountIncompleteFlowResultLauncher.launch(
                    SocialAccountCompletionActivity.createIntent(this),
                )
            }

            is ItmConnectViewModel.SingleEvent.GoToStoreLoc -> {
                storeLocatorActivityResultLauncher.launch(
                    StoreLocatorLauncherParams(StoreType.DRIVE),
                )
            }

            is ItmConnectViewModel.SingleEvent.ChooseStore -> {
                handleStoreStatus(redirection.storeStatus)
            }
        }
    }
}
