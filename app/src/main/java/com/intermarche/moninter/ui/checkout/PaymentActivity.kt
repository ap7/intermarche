package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel
    lateinit var viewManager: PaymentViewManager

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                           isDisplayingCartSummary = false) { /* validate */ }
        viewManager = PaymentViewManager(rootView,
                                         model = viewModel.paymentSummary,
                                         defaultPaymentOption = viewModel.form.paymentMethod) { viewModel.form.paymentMethod = it }
    }

    override fun onSupportNavigateUp() = finish().let { true }
}