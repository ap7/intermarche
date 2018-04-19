package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor


class PaymentWebViewActivity : BaseActivity(R.layout.payment_webview_activity) {

    companion object {
        fun createIntent(source: Activity, url: String) = source.intentFor<PaymentWebViewActivity>().apply { putExtra(URL_PARAM, url) }
    }

    private val webView by bindView<WebView>(R.id.payment_webview)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO Waiting for paybox url working
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                return false
            }
        }


    }


}

private const val URL_PARAM = "URL"
