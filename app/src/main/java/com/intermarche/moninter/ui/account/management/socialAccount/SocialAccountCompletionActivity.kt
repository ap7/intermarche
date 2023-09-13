package com.intermarche.moninter.ui.account.management.socialAccount

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.SignOutActivity
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypeActivity
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocFlowType
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityResultContract
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorLauncherParams
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class SocialAccountCompletionActivity : BaseActivity(R.layout.generic_compose_view) {

    companion object {
        const val FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS =
            "FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS"
        const val FINISH_SOCIAL_ACCOUNT_COMPLETION_FAILURE =
            "FINISH_SOCIAL_ACCOUNT_COMPLETION_FAILURE"

        fun createIntent(source: Activity) =
            source.intentFor<SocialAccountCompletionActivity>()

        fun finishSocialAccountCompletion(source: Activity, isSuccess: Boolean) =
            source.intentFor<SocialAccountCompletionActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                action = if (isSuccess) {
                    FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS
                } else {
                    FINISH_SOCIAL_ACCOUNT_COMPLETION_FAILURE
                }
            }
    }

    @Inject
    lateinit var factory: SocialAccountCompletionViewModelFactory
    private val viewModel by viewModels<SocialAccountCompletionViewModel> { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.compose_view).setContent {
            MonInterTheme {
                ItmLoaderLarge()
            }
        }
        collectEvent()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        when (intent?.action) {
            FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS -> {
                setResult(RESULT_OK)
                finish()
            }
            FINISH_SOCIAL_ACCOUNT_COMPLETION_FAILURE -> {
                goTo(SignOutActivity.createIntent(this))
                setResult(RESULT_CANCELED)
                finish()
            }
            else -> Unit
        }
    }

    private fun collectEvent() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        SocialAccountCompletionViewModel.SingleEvent.Finish -> {
                            setResult(RESULT_CANCELED)
                            finish()
                        }
                        SocialAccountCompletionViewModel.SingleEvent.GoToAccountCompletionForm -> {
                            goTo(
                                SignUpTypeActivity.createIntent(
                                    this@SocialAccountCompletionActivity,
                                    isAccountIncompleteFlow = true,
                                ),
                            )
                        }
                        SocialAccountCompletionViewModel.SingleEvent.GoToStoreLoc -> {
                            goTo(
                                StoreLocatorActivityResultContract().createIntent(
                                    this@SocialAccountCompletionActivity,
                                    StoreLocatorLauncherParams(
                                        StoreType.DRIVE,
                                        flowType = StoreLocFlowType.SOCIAL_ACCOUNT_INCOMPLETE,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
