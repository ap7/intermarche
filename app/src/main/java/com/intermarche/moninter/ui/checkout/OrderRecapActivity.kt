package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.databinding.OrderRecapActivityBinding
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.addEventToCalendar
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.order_recap_activity.*
import javax.inject.Inject

class OrderRecapActivity : CheckoutFlowActivity(R.layout.new_order_recap_activity) {
    @Inject override lateinit var viewModel: CheckoutViewModel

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

    val disposable = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        tagManager.openOrderSummary()
        disposable += viewModel.orderSummary({ url -> openCustomTab(url)})
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::initViews)
    }

    override fun onSupportNavigateUp(): Boolean {
        gotToHomeActivity()
        return true
    }

    override fun onBackPressed() = gotToHomeActivity()

    private fun initViews(orderSummary: UiOrderSummary) {
        order_recap_details_group.show()
        orderNumberView.text = orderSummary.orderNumber
        cartAmountView.text = orderSummary.totalPayableLabel
        cartCountView.text = orderSummary.cartItemCountLabel
        slotLabelView.text = orderSummary.slotLabel
        accessModeView.text = orderSummary.accessModeLabel
        accessModeImageView.setImageResource(orderSummary.accesModeImageRes)
        storeLabelView.text = orderSummary.storeLabel
        storeAddressView.text = orderSummary.storeAddressLabel
        paymentMethodView.text = orderSummary.paymentOptionLabel
        addReminderButton.setOnClickListener {
            addEventToCalendar(title = getString(R.string.order_reminder_event_title),
                               startDate = viewModel.form.pickedSlot!!.startTime,
                               endDate = viewModel.form.pickedSlot!!.endTime,
                               location = orderSummary.store.fullAddress)
        }
        viewModel.form.pickedSlot?.let { (method, timeSlot) ->
            tagManager.logOrderRecap(timeSlot = timeSlot,
                                     method = method,
                                     orderId = orderSummary.orderRecap.orderId,
                                     totalPrice = orderSummary.totalPayable,
                                     cartTotalQuantity = orderSummary.cartItemCount,
                                     cashbackWasUsed = viewModel.useCashback,
                                     benefitCodeWasUsed = viewModel.currentBenefitCode != null,
                                     couponWasUsed = viewModel.userCoupons.isNotEmpty(),
                                     paymentMethod = viewModel.form.paymentMethod?.value)

            tagManager.sendOrderConfirmation(timeSlot = timeSlot,
                                             method = method,
                                             orderId = orderSummary.orderRecap.orderId,
                                             orderPlacement = orderSummary.orderPlacement,
                                             shippingFees = orderSummary.totalFees,
                                             cartItems = orderSummary.orderRecap.cartItemsSnap,
                                             totalPrice = orderSummary.totalPayable,
                                             cartId = orderSummary.orderRecap.cartId)
        }

        val binding by bind<OrderRecapActivityBinding>(R.id.order_recap_activity)
        binding.model = orderSummary.shopAnimations
    }

    private fun gotToHomeActivity() {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        tagManager.closeOrderSummary()
        goTo(HomeActivity.createIntent(this).apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) })
    }
}
