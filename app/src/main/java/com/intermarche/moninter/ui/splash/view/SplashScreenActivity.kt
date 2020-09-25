package com.intermarche.moninter.ui.splash.view

import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.splash_screen_layout.*

class SplashScreenActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {


    override val onFidClosed: () -> Unit
        get() = {
            if (!isCheckVersionServiceEmitting) {
                onAppVersionChecked()
            }
        }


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
        splash_app_version_text.wording = if (BuildConfig.DEBUG) {
            resources.getString(R.string.app_version_debug, BuildConfig.BUILD_TYPE, BuildConfig.HEADER_VERSION)
        } else resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        disposables += prepareApplicationData(appAvailableAction = ::onAppVersionChecked)
        tagManager.sendAppLaunchTag()
    }

    override fun onDestroy() {
        disposables.clear()
        if (!LocalFeatureFlipping.isQueueItEnabled()) tagManager.setBatchDoNotDisturbMode(false)
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) = when (requestCode) {
        OPTIONAL_UPDATE_REQUEST_CODE -> onAppVersionChecked()
        else -> super.onActivityResult(requestCode, resultCode, data)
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


}
