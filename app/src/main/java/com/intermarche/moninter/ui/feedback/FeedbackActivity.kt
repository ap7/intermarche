package com.intermarche.moninter.ui.feedback

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.local.feedback.FeedbackType
import com.intermarche.moninter.data.local.feedback.FeedbackType.IN_APP_GENERIC
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toast
import kotlinx.android.synthetic.main.feedback_webview_activity.*

class FeedbackActivity : AppCompatActivity() {

    private val surveyUrl: String
        get() {
            val queryString = "appVersion=${BuildConfig.VERSION_NAME}&deviceType=${Build.MODEL}&osVersion=Android_${Build.VERSION.RELEASE}"

            return when {
                intent.hasExtra(ARG_FEEDBACK_TYPE) -> {
                    val feedbackType = intent.getSerializableExtra(ARG_FEEDBACK_TYPE) as FeedbackType
                    "${BuildConfig.FEEDBACK_URL}/${feedbackType.urlSuffix}?$queryString"
                }

                intent.data != null -> {
                    val urlSuffix = intent.data.lastPathSegment
                    "${BuildConfig.FEEDBACK_URL}/$urlSuffix?$queryString"
                }
                else -> {
                    throw IllegalStateException("No URL provided for feedback")
                }
            }
        }


    companion object {
        private const val ARG_FEEDBACK_TYPE = "FEEDBACK_TYPE"

        fun createIntent(context: Context, feedbackType: FeedbackType = IN_APP_GENERIC) = context.intentFor<FeedbackActivity>().apply {
            putExtra(ARG_FEEDBACK_TYPE, feedbackType)
        }
    }

    /**
     * Client for webview, that will allow overriding URL on feedback complete
     */
    private val webviewClient: WebViewClient = object : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url ?: return false
            when {
                url.isFeedbackUrl() -> finish().also { toast(R.string.feedback_callback_message) }
                else -> openCustomTab(url)
            }

            return true
        }
    }

    /**
     * Chrome Client that will activate content loading progressbar
     */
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.feedback_webview_activity)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initWebView()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        webview.webViewClient = webviewClient
        webview.webChromeClient = webChromeClient
        webview.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = true
        }
        webview.loadUrl(surveyUrl)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

private fun Uri.isFeedbackUrl() =
        host.contains("intermarche.com", true) && pathSegments.contains("feedback")