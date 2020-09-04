package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.CANCEL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.SUCCESS
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.toJavaArrayList
import javax.inject.Inject


class PaymentWebViewActivity : CheckoutFlowActivity(R.layout.payment_webview_activity,needReWording = false) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    companion object {
        fun createIntent(source: Activity, url: String, useCashback: Boolean = false, cartItemsSnap: List<Item>, cartId: String?) = source.intentFor<PaymentWebViewActivity>().apply {
            putExtra(URL_PARAM, url)
            putExtra(USE_CASHBACK_PARAM, useCashback)

            putExtra(CART_ITEMS_SNAP, cartItemsSnap.toJavaArrayList())
            putExtra(CART_ID, cartId)
        }

        const val PAYMENT_STATUS_PARAMETER = "PAYMENT_STATUS_PARAMETER"
    }

    private val webView by bindView<WebView>(R.id.payment_webview)
    private var dialog: AlertDialog? = null

    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var crashlyticsExceptionReporter: ExceptionReporter

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
    }
    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        val url = intent.getStringExtra(URL_PARAM)
        val cartItemsSnap: ArrayList<Item> = intent.getParcelableArrayListExtra<Item>(CART_ITEMS_SNAP)
        val cartId: String = intent.getStringExtra(CART_ID)

        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {

            /**
             * For API < 24(not included) the deprecated override is called.
             */
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return url?.let { shouldOverrideUrl(Uri.parse(url)) } ?: false
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                return shouldOverrideUrl(request.url)
            }

            private fun shouldOverrideUrl(url: Uri): Boolean {
                when {
                    url.isPaymentUrl() -> {
                        viewModel.orderRecap = url.getQueryParameter(ORDER_ID_QUERY_PARAM)?.let { OrderRecap(it, cartItemsSnap.toList(), cartId) }
                        tagManager.sendOrderWithPaymentConfirmed()
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, SUCCESS) })
                        finish()
                    }
                    url.isCancelUrl() -> {
                        tagManager.sendPaymentCBFail(CANCEL)
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                    url.isPaymentFailUrl() -> {
                        tagManager.sendPaymentCBFail(FAIL)
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, FAIL) })
                        finish()
                    }
                    url.isPaymentFailSecurityUrl() -> {
                        logPayBoxException()
                        tagManager.sendPaymentCBFail(FAIL_SECURITY)
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, FAIL_SECURITY) })
                        finish()
                    }
                    url.isPaymentTimeoutUrl() -> {
                        tagManager.sendPaymentCBFail(TIMEOUT)
                        logPayBoxException()
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, TIMEOUT) })
                        finish()
                    }
                    url.isPaymentErrorUrl() -> {
                        tagManager.sendPaymentCBFail(ERROR)
                        logPayBoxException()
                        setResult(Activity.RESULT_OK, Intent().apply { putExtra(PAYMENT_STATUS_PARAMETER, ERROR) })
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


    private fun displayCashbackAlertDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.payment_cashback_alert_title)
            setMessage(getString(R.string.payment_cashback_alert_message))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    private fun logPayBoxException() {
        crashlyticsExceptionReporter.reportException(PayBoxNotFatalException())
    }

    private fun Uri.isPaymentUrl() = this.toString().contains(BuildConfig.PAYMENT_SUCCESS_PATH, true)
    private fun Uri.isCancelUrl() = this.toString().contains(BuildConfig.PAYMENT_CANCEL_PATH, true)
    private fun Uri.isPaymentFailUrl() = this.toString().contains(BuildConfig.PAYMENT_FAIL_PATH, true)
    private fun Uri.isPaymentFailSecurityUrl() = this.toString().contains(BuildConfig.PAYMENT_FAIL_SECURITY_PATH, true)
    private fun Uri.isPaymentTimeoutUrl() = this.toString().contains(BuildConfig.PAYMENT_TIMEOUT_PATH, true)
    private fun Uri.isPaymentErrorUrl() = this.toString().contains(BuildConfig.PAYMENT_ERROR_PATH, true)
}

private const val ORDER_ID_QUERY_PARAM = "NumeroCommande"

private const val URL_PARAM = "URL"
private const val USE_CASHBACK_PARAM = "USE_CASHBACK"
private const val CART_ITEMS_SNAP = "CART_ITEMS_SNAP"
private const val CART_ID = "CART_ID"