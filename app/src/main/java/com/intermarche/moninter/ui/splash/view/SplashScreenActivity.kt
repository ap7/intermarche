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
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.splash_screen_layout.*
import javax.inject.Inject

class SplashScreenActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {
    override val onFidClosed: () -> Unit
        get() = {
            openApplication()
        }

    @Inject lateinit var viewModel: SplashViewModel
    val batchAlreadyResetPrefKey = "batch_already_reset"
    lateinit var batchSharedPefs: SharedPreferences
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
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        splash_app_version_text.text = resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        disposables += checkApplicationStatus(appAvailableAction = ::openApplication)
        tagManager.sendAppLaunchTag()
        batchSharedPefs = getSharedPreferences("batch_migration", Context.MODE_PRIVATE)
    }

    override fun onDestroy() {
        disposables.clear()
        tagManager.setBatchDoNotDisturbMode(false)
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        OPTIONAL_UPDATE_REQUEST_CODE -> openApplication()
        OnboardingActivity.SHOW_ON_BOARDING_REQUEST -> {
            viewModel.dontShowOnBoardingNextTime()
            redirectToApp()
        }
        else -> super.onActivityResult(requestCode, resultCode, data)
    }


    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun openApplication() {
        if (!couldLaunchNextActivity || isCheckVersionServiceEmitting) {
            return
        }
        splash_image.pauseAnimation()
        if (viewModel.shouldShowOnBoarding()) {
            goTo(OnboardingActivity.createIntent(this), OnboardingActivity.SHOW_ON_BOARDING_REQUEST)
        } else {
            redirectToApp()
        }
        shouldShowDidomi = true
    }

    private fun redirectToApp() {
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
