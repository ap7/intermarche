package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class ItmWebViewActivity : BaseActivity(R.layout.generic_activity_nocart_compose, needReWording = false) {

    companion object {
        private const val KEY_WEBVIEW_URL = "KEY_WEBVIEW_URL"
        private const val KEY_WEBVIEW_TITLE = "KEY_WEBVIEW_TITLE"
        fun createIntent(
            source: Context,
            url: String,
            pageTitle: Int,
        ) = source.intentFor<ItmWebViewActivity>().apply {
            putExtra(KEY_WEBVIEW_URL, url)
            putExtra(KEY_WEBVIEW_TITLE, pageTitle)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        findViewById<ComposeView>(R.id.generic_compose_view).setContent {
            MonInterTheme {
                ItmWebview(intent.getStringExtra(KEY_WEBVIEW_URL) ?: "")
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setTitle(intent.getIntExtra(KEY_WEBVIEW_TITLE, R.string.app_name))
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
