package com.intermarche.moninter.system

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class PaymentValidationActivity : AppCompatActivity(R.layout.splash_screen_layout) {
    @Inject lateinit var viewModelFactory: PaymentValidationViewModelFactory

    lateinit var viewModel: PaymentValidationViewModel

    companion object {
        const val EXTRA_TOKEN = "extra-token"
        const val ACTION_PAYMENT_RETRY = "action-payment-retry"
        fun createIntent(context: Context, token: String?) = Intent(context, PaymentValidationActivity::class.java).apply {
            putExtra(EXTRA_TOKEN, token)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            injector.checkoutComponent().inject(this)
        } catch(e: Exception) {
            // abort if checkout component not ready.
            handleRedirection(PaymentValidationViewModel.ERROR_ACTION_DROP)
        }

        super.onCreate(savedInstanceState)

        viewModel = getViewModel {
            viewModelFactory.supply()
        }

        if (!(application as MonInterApplication).isActivityOpen(PaymentActivity::class.java.name)){
            handleRedirection(PaymentValidationViewModel.ERROR_ACTION_DROP)
            return
        }

        viewModel.resultObserver.observe(this, Observer { commandId ->
            handleRedirection(commandId)
        })

        intent.getStringExtra(EXTRA_TOKEN)?.let { token ->
            viewModel.validatePayment(token)
        } ?: finish()
    }

    private fun handleRedirection(commandId: String?) {
        when (commandId) {
            PaymentValidationViewModel.ERROR_ACTION_RETRY -> goTo(PaymentActivity.createIntent(this).apply {
                action = ACTION_PAYMENT_RETRY
            })

            PaymentValidationViewModel.ERROR_ACTION_DROP -> goTo(ShoppingCartActivity.createIntent(this, R.string.payment_validation_error_drop))

            PaymentValidationViewModel.ERROR_ACTION_PAYMENT_REFUSED -> goTo(ShoppingCartActivity.createIntent(this, R.string.error_validation_payment_refused))

            else -> goTo(PaymentActivity.createIntent(this).apply {
                putExtra(PaymentActivity.PAYLINE_PAYMENT_COMMAND_ID, commandId)
            })
        }
        
        finish()
    }
}
