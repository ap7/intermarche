package com.intermarche.moninter.ui.feedback

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.feedback_webview_activity.*

class FeedbackActivity : AppCompatActivity() {

    private val surveyUrl: String by lazy {
        "${BuildConfig.FEEDBACK_URL}?appVersion=${BuildConfig.VERSION_NAME}&deviceType=${Build.MODEL}&osVersion=Android_${Build.VERSION.RELEASE}"
    }

    companion object {
        fun createIntent(context: Context) = context.intentFor<FeedbackActivity>()
    }

    private val webviewClient: WebViewClient = object : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url ?: return false
            when {
                url.toString().endsWith("intermarche.com/feedback") -> finish()
                else -> openCustomTab(url)
            }

            return true
        }
    }


    private val webChromeClient: WebChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            if (newProgress >= 100) {
                progress.go()
            } else {
                progress.show()
                progress.progress = newProgress
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.feedback_webview_activity)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        webview.webViewClient = webviewClient
        webview.webChromeClient = webChromeClient
        webview.settings.javaScriptEnabled = true

        webview.loadUrl(surveyUrl)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}