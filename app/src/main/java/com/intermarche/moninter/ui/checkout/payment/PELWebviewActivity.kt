package com.intermarche.moninter.ui.checkout.payment


import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.system.CART_PATH
import com.intermarche.moninter.databinding.PelWebviewActivityBinding
import com.intermarche.moninter.system.PaymentValidationViewModel
import com.intermarche.moninter.system.PaymentValidationViewModelFactory
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity.Companion.PAYLINE_TOKEN_PARAMETER_NAME
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class PELWebViewActivity : CheckoutFlowActivity(R.layout.pel_webview_activity, needReWording = false) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    companion object {
        fun createIntent(source: Activity, url: String, useCashback : Boolean = false) = source.intentFor<PELWebViewActivity>().apply {
            putExtra(URL_PARAM, url)
            putExtra(USE_CASHBACK_PARAM, useCashback)
        }

        private const val PAYMENT_VALIDATION = "/paiement/validation"
    }

    private val bindings by bind<PelWebviewActivityBinding>(R.id.pel_webview_activity)
    @Inject lateinit var paymentValidationViewModelFactory: PaymentValidationViewModelFactory
    val paymentValidationViewModel: PaymentValidationViewModel by viewModels { paymentValidationViewModelFactory }

    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var crashlyticsExceptionReporter: ExceptionReporter


    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        val url = intent.getStringExtra(URL_PARAM)?: return finish()

        paymentValidationViewModel.resultObserver.observe(this, Observer { redirectionKey ->
            handleRedirection(redirectionKey)
        })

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

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                return shouldOverrideUrl(request.url)
            }


            private fun shouldOverrideUrl(url: Uri): Boolean {
                if (url.scheme == BuildConfig.APP_SCHEME
                    && url.host == BuildConfig.APP_HOST) {
                    when {
                        url.encodedPath?.matches(PAYMENT_VALIDATION.toRegex()) == true -> {
                            val token = url.getQueryParameter(PAYLINE_TOKEN_PARAMETER_NAME)
                            token?.let {
                                paymentValidationViewModel.validatePayment(it)
                            }?: run {
                                handleRedirection(PaymentValidationViewModel.ERROR_ACTION_DROP)
                            }
                        }
                        url.encodedPath?.matches(CART_PATH.toRegex()) == true -> {
                            handleRedirection(PaymentValidationViewModel.ERROR_ACTION_DROP)
                        }
                        else -> {
                            handleRedirection(PaymentValidationViewModel.PAYLINE_DEEPLINK_ERROR_ACTION)
                        }
                    }
                    return true
                } else {
                    return false
                }
            }
        }
        webView.loadUrl(url)
        if (intent.getBooleanExtra(USE_CASHBACK_PARAM, false)) displayCashbackAlertDialog()
    }


    private fun handleRedirection(redirectionKey: String) {
        when (redirectionKey) {
            PaymentValidationViewModel.ORDER_SUCCESS -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ORDER_SUCCESS_ACTION
            })

            PaymentValidationViewModel.ERROR_TIMEOUT -> {
                tagManager.tagEvent(this, getString(R.string.interaction_mkp_payment_state), getString(
                    R.string.interaction_timeout))
                goTo(HomeActivity.createIntent(this).apply {
                    action = HomeActivity.SHOW_CHECK_ORDER_STATUS_POPUP
                })
            }

            PaymentValidationViewModel.ERROR_INVALID_SNAPSHOT -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_INVALID_SNAPSHOT_ACTION
            })

            PaymentValidationViewModel.PAYLINE_DEEPLINK_ERROR_ACTION -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_DEEPLINK_ERROR_ACTION
            })

            PaymentValidationViewModel.ERROR_MEAN_OF_PAYMENT -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_MEAN_OF_PAYMENT_ACTION
            })

            PaymentValidationViewModel.ERROR_SESSION_EXPIRED -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_SESSION_EXPIRED_ACTION
            })

            //Legacy
            PaymentValidationViewModel.ERROR_ACTION_PAYMENT_REFUSED -> goTo(ShoppingCartActivity.createIntent(this, R.string.error_validation_payment_refused))

            PaymentValidationViewModel.ERROR_ACTION_DROP -> goTo(ShoppingCartActivity.createIntent(this, R.string.payment_validation_error_drop))
        }

        finish()
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)

    }
}

private const val URL_PARAM = "URL"
