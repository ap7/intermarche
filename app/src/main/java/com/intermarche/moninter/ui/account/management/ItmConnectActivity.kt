package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectViewModel.SingleEvent.LaunchChromeCustomTabFromIntent
import com.intermarche.moninter.ui.account.signup.SignUpTypeActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject
import kotlinx.coroutines.launch

class ItmConnectActivity : BaseActivity(R.layout.generic_compose_view) {

    // ===============================================
    // Companion object
    // ===============================================

    companion object {
        private const val AUTH_REQUEST_CODE = 150
        private const val AUTO_CLOSE_MODE = "AutoClose"
        const val CONNECT_WITH_GOOGLE_KEY = "CONNECT_WITH_GOOGLE_KEY"
        private fun createAutoCloseIntent(source: Activity) =
            source.intentFor<ItmConnectActivity>().apply {
                putExtra(AUTO_CLOSE_MODE, AUTO_CLOSE_MODE)
            }

        fun createIntent(source: Activity, withGoogle: Boolean = false) =
            source.intentFor<ItmConnectActivity>().apply {
                putExtra(CONNECT_WITH_GOOGLE_KEY, withGoogle)
            }
    }

    // ===============================================
    // Fields
    // ===============================================

    @Inject
    lateinit var factory: ItmConnectViewModelFactory
    private val viewModel by viewModels<ItmConnectViewModel> { factory }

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
                val state = viewModel.state.collectAsState()
                ItmConnectScreen(
                    state = state.value,
                    onSelectOption = viewModel::onSelectOption,
                    onValidateLocalCartChoice = viewModel::onValidateLocalCartChoice,
                    onUserBlocked = {
                        showCustomTabSignOut()
                        setResult(RESULT_CANCELED)
                    }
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            data?.let {
                viewModel.handleItmConnectResponse(it)
            } ?: viewModel.showGlobalTechnicalError()
        } else {
            onRedirection(ItmConnectViewModel.SingleEvent.FinishWithCanceled)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }

    override fun onSignOut() {
        super.onSignOut()
        goTo(createAutoCloseIntent(this))
    }
// ================================================
// Private
// ================================================

    private fun onRedirection(redirection: ItmConnectViewModel.SingleEvent) {
        when (redirection) {
            is LaunchChromeCustomTabFromIntent -> goTo(redirection.intent, AUTH_REQUEST_CODE)
            is ItmConnectViewModel.SingleEvent.FinishWithSuccess -> {
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_signin_sign_in),
                    eventLabel = getString(R.string.event_label_succes)
                )
                setResult(RESULT_OK)
                finish()
            }
            is ItmConnectViewModel.SingleEvent.FinishWithFailure -> {
                tagManager.tagEvent(
                    appellant = getString(R.string.interaction_signin_sign_in),
                    eventLabel = getString(R.string.event_label_fail)
                )
                finish()
            }
            is ItmConnectViewModel.SingleEvent.FinishWithCanceled -> {
                setResult(RESULT_CANCELED)
                finish()
            }
            is ItmConnectViewModel.SingleEvent.FinishAndGoToAccountCompletion -> {
                goTo(
                    SignUpTypeActivity.createIntent(
                        this,
                        minimalAccountInfo = redirection.minimalAccountInfo
                    )
                )
                finish()
            }
            is ItmConnectViewModel.SingleEvent.FinishAndGoToStoreLoc -> {
                // つづく
            }
        }
    }
}
