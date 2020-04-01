package com.intermarche.moninter.ui.splash.view

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import com.batch.android.Batch
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.onboarding.OnboardingActivity
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.monInterApplication
import com.queue_it.androidsdk.Error
import com.queue_it.androidsdk.QueueITEngine
import com.queue_it.androidsdk.QueueITException
import com.queue_it.androidsdk.QueueListener
import com.queue_it.androidsdk.QueuePassedInfo
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.splash_screen_layout.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class SplashScreenActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate, QueueListener {
    override fun onQueuePassed(queuePassedInfo: QueuePassedInfo?) {
        lunchApp()
    }

    override fun onQueueItUnavailable() {
        Timber.e("Queue It Unavailable")
        lunchApp()
    }

    override fun onQueueViewWillOpen() {
    }

    override fun onQueueDisabled() {
        Timber.e("Queue It disabled")

        lunchApp()
    }

    override fun onError(error: Error?, errorMessage: String?) {
        lunchApp()
    }

    override val onFidClosed: () -> Unit
        get() = {
            lunchApp()
        }

    @Inject lateinit var viewModel: SplashViewModel
    private val batchAlreadyResetPrefKey = "batch_already_reset"
    private lateinit var batchSharedPefs: SharedPreferences
    private val disposables = CompositeDisposable()

    companion object {
        const val OPTIONAL_UPDATE_REQUEST_CODE = 7465
        const val QUEUE_CUSTOMER_ID = "intermarche"
        const val QUEUE_EVENT_ID = "testevent1"
        const val QUEUE_LAYOUT_NAME = "PPR test event"
    }

    /**
     * Feedback button should not be present on this screen.
     */
    override val mustHideFeedbackButton: Boolean = true

    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        splash_app_version_text.text = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        disposables += checkApplicationStatus(appAvailableAction = ::onAppVersionChecked)
        tagManager.sendAppLaunchTag()
        batchSharedPefs = getSharedPreferences("batch_migration", Context.MODE_PRIVATE)
    }

    override fun onDestroy() {
        disposables.clear()
        tagManager.setBatchDoNotDisturbMode(false)
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        OPTIONAL_UPDATE_REQUEST_CODE -> lunchApp()
        OnboardingActivity.SHOW_ON_BOARDING_REQUEST -> {
            viewModel.dontShowOnBoardingNextTime()
            manageRedirectionWhenNoOnboarding()
        }
        else -> super.onActivityResult(requestCode, resultCode, data)
    }


    /* ***************** */
    /*      Private      */
    /* ***************** */
    private fun onAppVersionChecked() {
        val engine = QueueITEngine(this, QUEUE_CUSTOMER_ID, QUEUE_EVENT_ID, QUEUE_LAYOUT_NAME, Locale.FRANCE.language, this)
        try {
            engine.run(this)
        } catch (e: QueueITException) {
            Timber.e(e.toString())
            lunchApp()
        }
    }

    private fun lunchApp() {
        if (!couldLaunchNextActivity || isCheckVersionServiceEmitting) {
            return
        }
        splash_image.pauseAnimation()
        monInterApplication.initApp()
        if (viewModel.shouldShowOnBoarding()) {
            goTo(OnboardingActivity.createIntent(this), OnboardingActivity.SHOW_ON_BOARDING_REQUEST)
        } else {
            manageRedirectionWhenNoOnboarding()
        }
        shouldShowDidomi = true
    }

    private fun manageRedirectionWhenNoOnboarding() {
        if (viewModel.isFreshVisitor) {
            goTo(WelcomeActivity.createIntent(this))
        } else {
            goTo(HomeActivity.createIntent(this))
        }
        finish()
    }

    /* *************************** */
    /*  Mandatory Update Delegate  */
    /* *************************** */

    override fun onUpdate(url: String) {
        startActivity(createIntent(url))
    }

    override fun onCancel() {
        finish()
    }

    override fun onResume() {
        super.onResume()

        if (!batchSharedPefs.getBoolean(batchAlreadyResetPrefKey, false)) {
            Batch.User.editor().clearAttributes().clearTags().save()
            batchSharedPefs.edit().putBoolean(batchAlreadyResetPrefKey, true).apply()
        }
        tagManager.sendAppLaunchTag()
        tagManager.setBatchDoNotDisturbMode(true)

    }

}
