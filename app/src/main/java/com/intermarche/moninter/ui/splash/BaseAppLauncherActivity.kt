package com.intermarche.moninter.ui.splash

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.launch
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.batch.android.Batch
import com.batch.android.Batch.Messaging
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.NoOnBoardingToShow
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowInstallOnBoarding
import com.intermarche.moninter.domain.remoteconfig.onboardingtemplates.GetRemoteOnboardingTemplatesUseCase.OnBoardingResultType.ShowUpdateOnBoarding
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versionstatus.Configuration
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.startup.RemoteConfigSyncerStartWorker
import com.intermarche.moninter.system.ACCOUNT_VALIDATION_PATH
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.system.ShortcutToIntentMapper
import com.intermarche.moninter.system.UserNoAuthenticated
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.tools.wording.WordingService
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.account.loyalty.FullScreenLoyaltyCardActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.shared.views.BarcodeView
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

abstract class BaseAppLauncherActivity(layoutId: Int) :
    BaseActivity(layoutId),
    MandatoryUpdateDialog.Delegate {
    @Inject
    lateinit var viewModelFacotry: SplashViewModelFactory

    @Inject
    lateinit var wordingRepository: WordingRepository

    @Inject
    lateinit var remoteConfigSyncerStartWorker: RemoteConfigSyncerStartWorker

    @Inject
    lateinit var mobileNotificationsManager: MobileNotificationsManager

    val viewModel by viewModels<SplashViewModel> {
        viewModelFacotry
    }
    val loyaltyView by lazy<View> {
        findViewById(R.id.loyalty_layout)
    }

    companion object {
        private const val batchAlreadyResetPrefKey = "batch_already_reset"
    }

    private lateinit var batchSharedPefs: SharedPreferences
    var couldLaunchNextActivity: Boolean = true
    private val updateLauncher =
        registerForActivityResult(UpdateMandatoryResultContract()) {
            lunchApp()
        }

    private val fullScreenLoyaltyCardLauncher =
        registerForActivityResult(FullScreenLoyaltyCardActivityResultContract()) {
            couldLaunchNextActivity = true
        }

    private val queueActivityResultLauncher =
        registerForActivityResult(QueueActivityResultContract()) {
            val appVersionInfos = viewModel.appVersionInfos.value
            processVersionStatus(appVersionInfos?.first, appVersionInfos?.second)
        }

    @SuppressLint("CheckResult")
    override fun onCreate(savedInstanceState: Bundle?) {
        Messaging.setDoNotDisturbEnabled(true)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        WordingService.init(wordingRepository)
        batchSharedPefs = getSharedPreferences("batch_migration", Context.MODE_PRIVATE)
        manageLoyaltyCard()
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.appVersionInfos.filterNotNull().collectLatest {
                    val appVersionInfos = it.first
                    val configuration = it.second

                    if (FeatureFlippingConfig.isQueueitEnabled()) {
                        queueActivityResultLauncher.launch()
                    } else {
                        processVersionStatus(appVersionInfos, configuration)
                    }
                }
            }
        }
    }

    private fun manageLoyaltyCard() {
        lifecycleScope.launch {
            val cardNumber = viewModel.getUserCardNumber()
            if (cardNumber.isNullOrEmpty()) {
                loyaltyView.go()
            } else {
                loyaltyView.show()
                findViewById<BarcodeView>(R.id.kiwi_barcode).code = cardNumber
            }
            loyaltyView.setOnTouchListener { v, event ->
                v.performClick()
                if (couldLaunchNextActivity) {
                    couldLaunchNextActivity = false
                    fullScreenLoyaltyCardLauncher.launch()
                    return@setOnTouchListener true
                } else {
                    return@setOnTouchListener false
                }
            }
        }
    }

    private fun processVersionStatus(
        appVersionInfos: Result<AppVersionInfos>?,
        configuration: Result<Configuration>?,
    ) {
        if (appVersionInfos != null) {
            appVersionInfos.onSuccess { versionInfos ->
                val message = versionInfos.message
                message?.let {
                    when (versionInfos.status) {
                        AppVersionInfos.Status.BLOCKED -> displayBlockedDialog(
                            message,
                        )

                        AppVersionInfos.Status.OPTIONAL_UPDATE -> displayOptionalUpdateDialog(
                            message,
                            versionInfos.lastAppUrl,
                        ) { lunchApp() }

                        AppVersionInfos.Status.MANDATORY_UPDATE -> displayMandatoryUpdateDialog(
                            message,
                            versionInfos.lastAppUrl,
                        )

                        else -> {
                            lunchApp()
                        }
                    }
                } ?: kotlin.run {
                    lunchApp()
                }
            }.onFailure {
                Timber.e(it.toString())
                lunchApp()
            }
        } else {
            if (configuration != null) {
                configuration.onSuccess {
                    displayBlockedDialog(it) {
                        lunchApp()
                    }
                }.onFailure {
                    Timber.e(it.toString())
                    lunchApp()
                }
            } else {
                lunchApp()
            }
        }
    }

    private fun lunchApp() {
        if (!couldLaunchNextActivity) {
            return
        }
        remoteConfigSyncerStartWorker.setup(ProcessLifecycleOwner.get().lifecycle)

        viewModel.deepLink?.let {
            lifecycleScope.launch {
                uriToIntentMapper.dispatchData(it)
                    .onSuccess {
                        reachActivity(it)
                        viewModel.deepLink = null
                        finish()
                    }.onFailure {
                        handleErrorDispatchDeeplink(it)
                        viewModel.deepLink = null
                        finish()
                    }
            }
        } ?: viewModel.shortcut?.let {
            ShortcutToIntentMapper(this, it).redirectionIntent?.let { redirectionIntent ->
                goTo(redirectionIntent)
            }
            viewModel.shortcut = null
            finish()
        } ?: let {
            lifecycleScope.launch {
                viewModel.getAppOnboarding()
                    .onSuccess {
                        when (it) {
                            is NoOnBoardingToShow -> goTo(manageRedirectionWhenNoOnboarding())
                            is ShowInstallOnBoarding ->
                                goTo(
                                    OnboardingActivity.createIntent(
                                        this@BaseAppLauncherActivity,
                                        false,
                                        it.templatesList,
                                    ),
                                )

                            is ShowUpdateOnBoarding -> goTo(
                                OnboardingActivity.createIntent(
                                    this@BaseAppLauncherActivity,
                                    true,
                                    it.templatesList,
                                ),
                            )
                        }
                        finish()
                    }.onFailure {
                        goTo(manageRedirectionWhenNoOnboarding())
                        finish()
                    }
            }
        }
    }

    protected fun reachActivity(intent: Intent) {
        startActivity(
            intent.apply {
                // If account validation then don't apply flags.
                this@BaseAppLauncherActivity.overridePendingTransition(0, 0)
                if (this.data?.encodedPath?.matches(ACCOUNT_VALIDATION_PATH.toRegex()) == false) {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            },
        )
    }

    protected suspend fun handleErrorDispatchDeeplink(throwable: Throwable) {
        Timber.e(throwable)
        if (throwable is UserNoAuthenticated) {
            requestAuthentication(throwable.intent)
        } else {
            reachActivity(manageRedirectionWhenNoOnboarding())
        }
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAppLaunchTag(
            isNotficationEnabled = mobileNotificationsManager.isSystemNotificationEnabled(),
        )
        if (!batchSharedPefs.getBoolean(batchAlreadyResetPrefKey, false)) {
            Batch.User.editor().clearAttributes().clearTags().save()
            batchSharedPefs.edit().putBoolean(batchAlreadyResetPrefKey, true).apply()
        }
    }

    private suspend fun manageRedirectionWhenNoOnboarding(): Intent {
        return withContext(Dispatchers.IO) {
            if (viewModel.isFreshVisitor()) {
                WelcomeActivity.createIntent(this@BaseAppLauncherActivity)
            } else {
                HomeActivity.createIntent(this@BaseAppLauncherActivity)
            }
        }
    }

    private fun displayBlockedDialog(message: AppVersionInfos.Message) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.ok) { dialog, _ ->
            dialog.dismiss()
            finish()
        }
        setCancelable(false)
    }.also { dialog = it }

    private fun displayOptionalUpdateDialog(
        message: AppVersionInfos.Message,
        updateUrl: String,
        action: () -> Unit,
    ) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { dialog, _ ->
            updateLauncher.launch(updateUrl)
            dialog.dismiss()
        }
        setNegativeButton(R.string.splash_dialog_update_later) { dialog, _ ->
            dialog.dismiss()
            action.invoke()
        }
        setCancelable(false)
    }.also { dialog = it }

    private fun displayMandatoryUpdateDialog(message: AppVersionInfos.Message, updateUrl: String) {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            MandatoryUpdateDialog.newInstance(message, updateUrl)
                .show(supportFragmentManager, "MandatoryUpdateDialog")
        } else {
            requestedMandatoryUpdate = MandatoryUpdateDialog.newInstance(message, updateUrl)
        }
    }

    override fun onUpdate(url: String) {
        updateLauncher.launch(url)
    }

    override fun onCancel() {
        finish()
    }

    override fun observeConsent() {
        // Nothing to do
    }
}

class UpdateMandatoryResultContract : ActivityResultContract<String, Unit>() {
    override fun createIntent(context: Context, input: String): Intent {
        return createIntent(input)
    }

    override fun parseResult(resultCode: Int, intent: Intent?) {
        // Nothing to do
    }
}

class FullScreenLoyaltyCardActivityResultContract : ActivityResultContract<Unit, Unit>() {
    override fun createIntent(context: Context, input: Unit): Intent {
        return FullScreenLoyaltyCardActivity.createIntent(context)
    }

    override fun parseResult(resultCode: Int, intent: Intent?) {
        // Nothing to do
    }
}

class QueueActivityResultContract : ActivityResultContract<Unit, Boolean>() {
    override fun createIntent(context: Context, input: Unit): Intent {
        return Intent(context, QueueActivity::class.java)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Boolean {
        return when (resultCode) {
            Activity.RESULT_OK -> {
                true
            }

            Activity.RESULT_CANCELED -> {
                false
            }

            else -> false
        }
    }
}
