@file:Suppress("WildcardImport")

package com.intermarche.moninter.system

import android.os.Bundle
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.feedback.FeedbackActivity.Companion.FEEDBACK_SEGMENT_KEY
import com.intermarche.moninter.ui.splash.BaseAppLauncherActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.splash_screen_layout.*
import kotlinx.coroutines.launch
import timber.log.Timber

class LinkDispatcherActivity :
    BaseAppLauncherActivity(R.layout.splash_screen_layout) {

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
                    (application as MonInterApplication).isAppRunning()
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
                    lifecycleScope.launch {
                        uriToIntentMapper.dispatchData(uri).onSuccess {
                            reachActivity(it)
                            finish()
                        }.onFailure {
                            handleErrorDispatchDeeplink(it)
                            finish()
                        }
                    }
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
        findViewById<TextView>(R.id.splash_app_version_text).text = if (BuildConfig.DEBUG) {
            resources.getString(
                R.string.app_version_debug,
                BuildConfig.BUILD_TYPE,
                BuildConfig.HEADER_VERSION,
                BuildConfig.VERSION_CODE
            )
        } else resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        lifecycleScope.launch {
            viewModel.doSplashScreen()
        }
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
