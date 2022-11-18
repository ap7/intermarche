@file:Suppress("WildcardImport")

package com.intermarche.moninter.system

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.feedback.FeedbackActivity.Companion.FEEDBACK_SEGMENT_KEY
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.splash_screen_layout.*
import timber.log.Timber

class LinkDispatcherActivity :
    SplashFidHelperActivity(R.layout.splash_screen_layout),
    MandatoryUpdateDialog.Delegate {

    private var finishRequest: Boolean = false

    override val onFidClosed: () -> Unit
        get() = {
            if (!isCheckVersionServiceEmitting) {
                onAppVersionChecked()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        try {
            // Started from a deep link
            intent.data?.let { uri ->
                // Only in case of feedback form openings
                if ((uri.pathSegments.firstOrNull()?.contains(FEEDBACK_SEGMENT_KEY) == true) &&
                    // We need to start app from the beginning when the Intent come from a
                    // batch push notification
                    !intent.hasExtra("batchPushPayload") &&
                    // Notice that is AppRunning is not reliable on every devices.
                    (application as MonInterApplication).isAppRunning(this)
                ) {
                    // If here, we shouldn't display Splashscreen but a simple loading view
                    // while redirecting to the proper deeplink screen
                    findViewById<ComposeView>(R.id.compose_view).apply {
                        show()
                        setContent {
                            MonInterTheme {
                                ItmLoaderLarge(modifier = Modifier.background(ItmColors.white))
                            }
                        }
                    }
                    uriToIntentMapper.dispatchData(uri)
                    finishRequest = true
                } else {
                    throw Exception("not able to continue application flow")
                }
            } ?: throw Exception("not able to handle deep link")
        } catch (e: Throwable) {
            Timber.e(e)
            continueDispatching()
        }
    }

    private fun continueDispatching() {
        viewModel.deepLink = intent.data
        viewModel.shortcut = intent?.action?.let { if (it.contains("shortcut")) it else null }
        splash_app_version_text.wording = if (BuildConfig.DEBUG) {
            resources.getString(
                R.string.app_version_debug,
                BuildConfig.BUILD_TYPE,
                BuildConfig.HEADER_VERSION,
                BuildConfig.VERSION_CODE
            )
        } else resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        prepareApplicationData(appAvailableAction = ::onAppVersionChecked)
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

    override fun onPause() {
        super.onPause()
        if (finishRequest) {
            finish()
            finishRequest = false
        }
    }
}
