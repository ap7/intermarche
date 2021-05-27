package com.intermarche.moninter.system

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_ACTION_DROP
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_ACTION_PAYMENT_REFUSED
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_INVALID_SNAPSHOT
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_MEAN_OF_PAYMENT
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_SESSION_EXPIRED
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ERROR_TIMEOUT
import com.intermarche.moninter.system.PaymentValidationViewModel.Companion.ORDER_SUCCESS
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class PaymentValidationActivity : BaseActivity(R.layout.splash_screen_layout) {
    @Inject lateinit var viewModelFactory: PaymentValidationViewModelFactory
    val viewModel: PaymentValidationViewModel by viewModels { viewModelFactory }

    companion object {
        const val EXTRA_TOKEN = "extra-token"
        const val STORED_CHECK_OUTDATA_KEY = "extra-checkout-data"
        fun createIntent(context: Context, token: String?, storedCheckoutData: CheckoutData?) = Intent(context, PaymentValidationActivity::class.java).apply {
            putExtra(EXTRA_TOKEN, token)
            putExtra(STORED_CHECK_OUTDATA_KEY, storedCheckoutData)
        }
    }

    private fun reCreateCheckoutScope(): Boolean {
        intent.getParcelableExtra<CheckoutData>(STORED_CHECK_OUTDATA_KEY)?.let {
            try {
                injector.initializeCheckoutComponent(it.deliveries, it.shoppingCartSummary)
                injector.checkoutComponent().inject(this)
                viewModel.resetCheckoutData(it)
                return true
            } catch (e: Exception) {
                CrashlyticsExceptionReporter.reportNotFatalException(Exception("reInjection error", e), "${this::class.java.simpleName}.onCreate()")
                return false
            }

        } ?: kotlin.run {
            return false
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            injector.checkoutComponent().inject(this)
        } catch (e: Exception) {
            val token = intent.getStringExtra(EXTRA_TOKEN)
            CrashlyticsExceptionReporter.reportNotFatalException(Exception("injection error, not in scope validation token: $token", e), "${this::class.java.simpleName}.onCreate()")
            if (!reCreateCheckoutScope()) {
                handleRedirection(ERROR_ACTION_DROP)
                return
            }
        }
        super.onCreate(savedInstanceState)

        if (!(application as MonInterApplication).isActivityOpen(PaymentActivity::class.java.name)) {
            handleRedirection(ERROR_ACTION_DROP)
            return
        }

        viewModel.resultObserver.observe(this, Observer { redirectionKey ->
            handleRedirection(redirectionKey)
        })

        intent.getStringExtra(EXTRA_TOKEN)?.let { token ->
            viewModel.validatePayment(token)
        } ?: finish()
    }

    private fun handleRedirection(redirectionKey: String) {
        when (redirectionKey) {
            ORDER_SUCCESS -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ORDER_SUCCESS_ACTION
            })

            ERROR_TIMEOUT -> {
                tagManager.tagEvent(this, getString(string.interaction_mkp_payment_state), getString(string.interaction_timeout))
                goTo(HomeActivity.createIntent(this).apply {
                    action = HomeActivity.SHOW_CHECK_ORDER_STATUS_POPUP
                })
            }

            ERROR_INVALID_SNAPSHOT -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_INVALID_SNAPSHOT_ACTION
            })

            ERROR_MEAN_OF_PAYMENT -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_MEAN_OF_PAYMENT_ACTION
            })

            ERROR_SESSION_EXPIRED -> goTo(PaymentActivity.createIntent(this).apply {
                action = PaymentActivity.PAYLINE_ERROR_SESSION_EXPIRED_ACTION
            })

            //Legacy
            ERROR_ACTION_PAYMENT_REFUSED -> goTo(ShoppingCartActivity.createIntent(this, R.string.error_validation_payment_refused))

            ERROR_ACTION_DROP -> goTo(ShoppingCartActivity.createIntent(this, R.string.payment_validation_error_drop))
        }

        finish()
    }
}
