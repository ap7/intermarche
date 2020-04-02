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
import com.intermarche.moninter.ui.splash.QueueActivity
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.monInterApplication
import com.intermarche.moninter.utils.rootView
import com.queue_it.androidsdk.Error
import com.queue_it.androidsdk.QueueITEngine
import com.queue_it.androidsdk.QueueITException
import com.queue_it.androidsdk.QueueListener
import com.queue_it.androidsdk.QueuePassedInfo
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.splash_screen_layout.*
import kotlinx.android.synthetic.main.splash_screen_layout.view.*
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

class SplashScreenActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {

    override val onFidClosed: () -> Unit
        get() = {
            lunchApp()
        }

    private val batchAlreadyResetPrefKey = "batch_already_reset"
    private lateinit var batchSharedPefs: SharedPreferences
    private val disposables = CompositeDisposable()

    companion object {
        const val OPTIONAL_UPDATE_REQUEST_CODE = 7465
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
        rootView.splash_image?.pauseAnimation()
        goTo(Intent(this, QueueActivity::class.java))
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