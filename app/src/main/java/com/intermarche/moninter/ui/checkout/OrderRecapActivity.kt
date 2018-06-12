package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.logOrderRecap
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.utils.addEventToCalendar
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class OrderRecapActivity : CheckoutFlowActivity(R.layout.order_recap_activity) {
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var tagManager: TagManager

    companion object {
        fun createIntent(source: Context) = source.intentFor<OrderRecapActivity>()
    }

    private val orderNumberView by bindView<TextView>(R.id.order_recap_num)
    private val cartAmountView by bindView<TextView>(R.id.order_recap_total)
    private val cartCountView by bindView<TextView>(R.id.order_recap_count)
    private val slotLabelView by bindView<TextView>(R.id.order_recap_slot)
    private val accessModeImageView by bindView<ImageView>(R.id.order_recap_slot_ic)
    private val accessModeView by bindView<TextView>(R.id.order_recap_access_mode)
    private val storeLabelView by bindView<TextView>(R.id.order_recap_store_label)
    private val storeAddressView by bindView<TextView>(R.id.order_recap_store_address)
    private val paymentMethodView by bindView<TextView>(R.id.order_recap_payment)
    private val addReminderButton by bindView<Button>(R.id.order_recap_add_reminder_button)


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowTitleEnabled(false)
        }
        initViews()

        viewModel.form.pickedSlot?.let {
            tagManager.logOrderRecap(it, viewModel.form.driveStore, viewModel.hasLoyaltyCard())
        }
    }

    private fun initViews() {
        viewModel.orderSummary()?.apply {
            orderNumberView.text = orderNumber
            cartAmountView.text = totalPayableLabel
            cartCountView.text = cartItemCountLabel
            slotLabelView.text = slotLabel
            accessModeView.text = accessModeLabel
            accessModeImageView.setImageResource(accesModeImageRes)
            storeLabelView.text = storeLabel
            storeAddressView.text = storeAddressLabel
            paymentMethodView.text = paymentOptionLabel

        }
        addReminderButton.setOnClickListener {
            addEventToCalendar(title = getString(R.string.order_reminder_event_title),
                               startDate = viewModel.form.pickedSlot!!.startTime,
                               endDate = viewModel.form.pickedSlot!!.endTime,
                               location = viewModel.form.driveStore.fullAddress)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        gotToHomeActivity()
        return true
    }

    override fun onBackPressed() = gotToHomeActivity()

    private fun gotToHomeActivity() {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        goTo(HomeActivity.createIntent(this).apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
    }
}
