package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.constraint.Group
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import java.util.Locale
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()
    }

    private val slotFeesView by bindView<TextView>(R.id.payment_fees_slot_value)
    private val slotFeesLabelView by bindView<TextView>(R.id.payment_fees_slot)
    private val floorFeesView by bindView<TextView>(R.id.payment_fees_floor_value)
    private val floorFeesGroupView by bindView<Group>(R.id.payment_group_fees_floor)
    private val liquidFeesView by bindView<TextView>(R.id.payment_fees_liquid_value)
    private val liquidFeesGroupView by bindView<Group>(R.id.payment_group_fees_liquid)
    private val totalCartView by bindView<TextView>(R.id.payment_total_cart_value)
    private val totalPayableView by bindView<TextView>(R.id.payment_total_payable_value)

    @Inject override lateinit var viewModel: CheckoutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                           isDisplayingCartSummary = false) { /* validate */ }
        initViews()
    }

    private fun initViews() {
        viewModel.pickedSlot!!.timeSlot.let {
            if (it.freeShipping) {
                slotFeesView.text = getString(R.string.payment_fees_shipping_free)
            } else {
                slotFeesView.text = PriceFormatter.format(Locale.getDefault(), currency, it.fees)
            }
        }
        if (viewModel.pickedSlot!!.method == Store.AccessMode.SHIPPING) {
            slotFeesLabelView.setText(R.string.payment_fees_shipping)
        }

        viewModel.pickedDeliveryMethod!!.volumeFees.let {
            if (it > 0.0) liquidFeesView.text = PriceFormatter.format(Locale.getDefault(), currency, it) else liquidFeesGroupView.go()
        }

        viewModel.pickedDeliveryMethod!!.locationFees.let {
            if (it > 0.0) floorFeesView.text = PriceFormatter.format(Locale.getDefault(), currency, it) else floorFeesGroupView.go()
        }

        totalCartView.text = viewModel.shoppingCartSummary.priceLabel
        totalPayableView.text = PriceFormatter.format(Locale.getDefault(), currency, viewModel.totalPayable)
    }

    override fun onSupportNavigateUp() = finish().let { true }
}