package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.CANCEL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.SUCCESS
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.tools.isFrFlavor
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.payment.PELWebViewActivity.Companion.RESULT_ERROR
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class PaymentWebViewActivity :
    CheckoutFlowActivity(R.layout.payment_webview_activity, needReWording = false) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    companion object {
        fun createIntent(source: Activity, url: String, useCashback: Boolean = false) =
            source.intentFor<PaymentWebViewActivity>().apply {
                putExtra(URL_PARAM, url)
                putExtra(USE_CASHBACK_PARAM, useCashback)
            }

        const val PAYMENT_STATUS_PARAMETER = "PAYMENT_STATUS_PARAMETER"
        const val PAYMENT_ORDER_ID_PARAMETER = "PAYMENT_ORDER_ID_PARAMETER"
        private const val ORDER_ID_QUERY_PARAM = "NumeroCommande"
        private const val ORDER_ID_QUERY_PARAM_PT = "OK"
        private const val URL_PARAM = "URL"
    }

    private val webView by bindView<WebView>(R.id.payment_webview)

    @Inject
    lateinit var crashlyticsExceptionReporter: ExceptionReporter

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        val url = intent.getStringExtra(URL_PARAM) ?: return finish()

        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {

            /**
             * For API < 24(not included) the deprecated override is called.
             */
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return url?.let { shouldOverrideUrl(Uri.parse(url)) } ?: false
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                return shouldOverrideUrl(request.url)
            }

            @Suppress("LongMethod")
            private fun shouldOverrideUrl(url: Uri): Boolean {
                when {
                    url.isPaymentUrl() -> {
                        tagManager.sendOrderWithPaymentConfirmed()
                        setResult(
                            Activity.RESULT_OK,
                            Intent().apply {
                                putExtra(PAYMENT_STATUS_PARAMETER, SUCCESS)
                                putExtra(
                                    PAYMENT_ORDER_ID_PARAMETER,
                                    url.getOrderIdFromUri()
                                )
                            }
                        )
                        finish()
                    }
                    url.isCancelUrl() -> {
                        tagManager.sendPaymentCBFail(CANCEL)
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                    url.isPaymentFailUrl() -> {
                        tagManager.sendPaymentCBFail(FAIL)
                        setResult(
                            RESULT_ERROR,
                            Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, FAIL) }
                        )
                        finish()
                    }
                    url.isPaymentFailSecurityUrl() -> {
                        logPayBoxException()
                        tagManager.sendPaymentCBFail(FAIL_SECURITY)
                        setResult(
                            RESULT_ERROR,
                            Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, FAIL_SECURITY) }
                        )
                        finish()
                    }
                    url.isPaymentTimeoutUrl() -> {
                        tagManager.sendPaymentCBFail(TIMEOUT)
                        logPayBoxException()
                        setResult(
                            RESULT_ERROR,
                            Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, TIMEOUT) }
                        )
                        finish()
                    }
                    url.isPaymentErrorUrl() -> {
                        tagManager.sendPaymentCBFail(ERROR)
                        logPayBoxException()
                        setResult(
                            RESULT_ERROR,
                            Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, ERROR) }
                        )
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
        if (intent.getBooleanExtra(USE_CASHBACK_PARAM, false)) displayCashbackAlertDialog()
    }

    private fun logPayBoxException() {
        crashlyticsExceptionReporter.reportException(PayBoxNotFatalException())
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun Uri.isPaymentUrl() =
        this.toString().contains(BuildConfig.PAYMENT_SUCCESS_PATH, true)

    private fun Uri.isCancelUrl() = this.toString().contains(BuildConfig.PAYMENT_CANCEL_PATH, true)
    private fun Uri.isPaymentFailUrl() =
        this.toString().contains(BuildConfig.PAYMENT_FAIL_PATH, true)

    private fun Uri.isPaymentFailSecurityUrl() =
        this.toString().contains(BuildConfig.PAYMENT_FAIL_SECURITY_PATH, true)

    private fun Uri.isPaymentTimeoutUrl() =
        this.toString().contains(BuildConfig.PAYMENT_TIMEOUT_PATH, true)

    private fun Uri.isPaymentErrorUrl() =
        this.toString().contains(BuildConfig.PAYMENT_ERROR_PATH, true)

    private fun Uri.getOrderIdFromUri(): String? {
        return if (isFrFlavor()) {
            this.getQueryParameter(ORDER_ID_QUERY_PARAM)
        } else {
            kotlin.runCatching {
                this.lastPathSegment?.split(ORDER_ID_QUERY_PARAM_PT)
                    ?.last()
            }.getOrNull()
        }
    }
}
