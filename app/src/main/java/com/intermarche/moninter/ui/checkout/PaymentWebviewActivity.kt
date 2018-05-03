package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class PaymentWebViewActivity : CheckoutFlowActivity(R.layout.payment_webview_activity) {


    companion object {
        fun createIntent(source: Activity, url: String) = source.intentFor<PaymentWebViewActivity>().apply { putExtra(URL_PARAM, url) }
        const val PAYMENT_STATUS_PARAMETER = "PAYMENT_STATUS_PARAMETER"
    }

    private val webView by bindView<WebView>(R.id.payment_webview)

    @Inject override lateinit var viewModel: CheckoutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra(URL_PARAM)

        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                when {
                    request.url.toString().contains(BuildConfig.PAYMENT_SUCCESS_PATH, true) -> {
                        viewModel.orderRecap = OrderRecap(request.url.getQueryParameter(ORDER_ID_QUERY_PARAM))
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, PaymentStatus.SUCCESS) })
                        finish()
                    }
                    request.url.toString().contains(BuildConfig.PAYMENT_CANCEL_PATH, true) -> {
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                    request.url.toString().contains(BuildConfig.PAYMENT_FAIL_PATH, true) -> {
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, PaymentStatus.FAIL) })
                        finish()
                    }
                    else -> {
                        return false
                    }
                }
                return true
            }
        }
        webView.loadUrl(url)
    }
}

enum class PaymentStatus {
    SUCCESS,
    CANCEL,
    FAIL
}

private const val ORDER_ID_QUERY_PARAM = "NumeroCommande"

private const val URL_PARAM = "URL"
