package com.intermarche.moninter.ui.splash.view

import android.os.Bundle
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.splash.BaseAppLauncherActivity
import kotlinx.coroutines.launch

class SplashScreenActivity :
    BaseAppLauncherActivity(R.layout.splash_screen_layout) {

    companion object {
        const val SPLASH_DELAY: Long = 2000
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
        findViewById<TextView>(R.id.splash_app_version_text).text = if (BuildConfig.DEBUG) {
            resources.getString(
                R.string.app_version_debug,
                BuildConfig.BUILD_TYPE,
                BuildConfig.HEADER_VERSION,
                BuildConfig.VERSION_CODE.toString(),
            )
        } else {
            resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        }
        lifecycleScope.launch {
            viewModel.doSplashScreen()
        }
    }
}
