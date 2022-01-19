package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.viewModels
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.PelWebviewActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentValidationViewModel.SingleEvent
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class PELWebViewActivity :
    CheckoutFlowActivity(R.layout.pel_webview_activity, needReWording = false) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    companion object {
        fun createIntent(
            source: Activity,
            url: String,
            useCashback: Boolean = false,
            isRetry: Boolean = false
        ) =
            source.intentFor<PELWebViewActivity>().apply {
                putExtra(URL_PARAM, url)
                putExtra(USE_CASHBACK_PARAM, useCashback)
                putExtra(IS_RETRY_PARAM, isRetry)
            }

        const val RESULT_ERROR = RESULT_FIRST_USER
        const val KEY_ERROR = "error"
        private const val URL_PARAM = "URL"
        private const val IS_RETRY_PARAM = "IS_RETRY"
    }

    private val bindings by bind<PelWebviewActivityBinding>(R.id.pel_webview_activity)

    @Inject
    lateinit var paymentValidationViewModelFactory: PaymentValidationViewModelFactory
    val paymentValidationViewModel: PaymentValidationViewModel by viewModels {
        paymentValidationViewModelFactory
    }

    @Inject
    lateinit var crashlyticsExceptionReporter: ExceptionReporter

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        val url = intent.getStringExtra(URL_PARAM) ?: return finish()

        paymentValidationViewModel.isRetry = intent.getBooleanExtra(IS_RETRY_PARAM, false)

        paymentValidationViewModel.singleEvent.observe(this) {
            when (it) {
                is SingleEvent.FinishSuccess -> {
                    setResult(RESULT_OK)
                    finish()
                }
                is SingleEvent.FinishError -> {
                    val intent = Intent()
                    intent.putExtra(KEY_ERROR, it.throwable)
                    setResult(RESULT_ERROR, intent)
                    finish()
                }
                is SingleEvent.BackToCart -> {
                    goTo(
                        ShoppingCartActivity.createIntent(
                            this,
                            R.string.payment_validation_error_drop
                        )
                    )
                    finish()
                }
                is SingleEvent.BackToHomeTagTimeout -> {
                    tagManager.tagEvent(
                        this, getString(R.string.interaction_mkp_payment_state),
                        getString(
                            R.string.interaction_timeout
                        )
                    )
                    goTo(
                        HomeActivity.createIntent(this).apply {
                            action = HomeActivity.SHOW_CHECK_ORDER_STATUS_POPUP
                        }
                    )
                }
            }
        }

        bindings.model = paymentValidationViewModel
        bindings.lifecycleOwner = this
        val webView = bindings.paymentWebview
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

            private fun shouldOverrideUrl(url: Uri): Boolean {
                if (url.scheme == BuildConfig.APP_SCHEME &&
                    url.host == BuildConfig.APP_HOST
                ) {
                    paymentValidationViewModel.handleRedirectUrl(url)
                    return true
                } else {
                    return false
                }
            }
        }
        webView.loadUrl(url)
        if (intent.getBooleanExtra(USE_CASHBACK_PARAM, false)) displayCashbackAlertDialog()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
