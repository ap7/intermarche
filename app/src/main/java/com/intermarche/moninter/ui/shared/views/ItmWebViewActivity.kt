package com.intermarche.moninter.ui.shared.views

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.system.INSTANT_GAMES
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.views.WebViewOverriderType.InstantGames.INSTANT_GAME_OVERRIDER
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class ItmWebViewActivity :
    BaseActivity(R.layout.generic_activity_nocart_compose, needReWording = false) {

    companion object {
        private const val KEY_WEBVIEW_URL = "KEY_WEBVIEW_URL"
        private const val KEY_WEBVIEW_TITLE = "KEY_WEBVIEW_TITLE"
        private const val KEY_WEBVIEW_OVERRIDER = "KEY_WEBVIEW_OVERRIDER"
        fun createIntent(
            source: Context,
            url: String,
            pageTitle: Int,
            overriderType: String = "",
        ) = source.intentFor<ItmWebViewActivity>().apply {
            putExtra(KEY_WEBVIEW_URL, url)
            putExtra(KEY_WEBVIEW_TITLE, pageTitle)
            putExtra(KEY_WEBVIEW_OVERRIDER, overriderType)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        val overrider = getOverriderType(intent.getStringExtra(KEY_WEBVIEW_OVERRIDER))
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                ItmWebview(
                    intent.getStringExtra(KEY_WEBVIEW_URL) ?: "",
                    overrider?.overrideUrl,
                ) {
                    overrider?.actionAfterOverride(this, it)
                }
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        // Mandatory, otherwise regular getString() doesn't get updated by Firebase i18n
        title = MonInterApplication.getStringI18N(
            intent.getIntExtra(
                KEY_WEBVIEW_TITLE,
                R.string.app_name,
            ),
        )
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    private fun getOverriderType(type: String?): WebViewOverriderType? {
        return if (type == INSTANT_GAME_OVERRIDER) {
            WebViewOverriderType.InstantGames
        } else {
            null
        }
    }
}

sealed class WebViewOverriderType(val overrideUrl: String = "") {

    abstract fun actionAfterOverride(activity: Activity, urlContent: String)

    object InstantGames : WebViewOverriderType(
        "${BuildConfig.APP_SCHEME}://${BuildConfig.APP_HOST}$INSTANT_GAMES",
    ) {
        const val INSTANT_GAME_OVERRIDER = "INSTANT_GAME_OVERRIDER"

        override fun actionAfterOverride(activity: Activity, urlContent: String) {
            activity.finish()
        }
    }
}
