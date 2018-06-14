package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.checkout.DeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliverySlotPickerActivity : BaseActivity(R.layout.delivery_slot_picker_activity), OnDialogClickListener {

    companion object {
        fun createIntent(source: Activity, deliveryMethod: Store.AccessMode) = source.intentFor<DeliverySlotPickerActivity>()
                .apply {
                    putExtra(ARG_DELIVERY_METHOD, deliveryMethod.value)
                }

        private const val ARG_DELIVERY_METHOD = "ARG_DELIVERY_METHOD"
        const val EXTRA_RESULT_SLOT = "EXTRA_RESULT_SLOT"
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var viewModel: CheckoutViewModel
    private lateinit var deliveryMethod: Store.AccessMode

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.extras.getString(ARG_DELIVERY_METHOD)?.let {
            deliveryMethod = Store.AccessMode.fromValue(it)!!
        } ?: throw IllegalStateException("Delivery method must be passed to ${this::class.java.canonicalName}")

        TimeSlotsView(rootView.findViewById(R.id.delivery_slot_picker_list),
                      deliveryMethod,
                      true,
                      viewModel.deliveryMethods[deliveryMethod]!!.daysList,
                      viewModel.loyaltyBenefitExpirationDate,
                      this::deliverySlotSelected)
    }

    override fun onSupportNavigateUp() = finish().let { true }

    //================================================
    // OnDialogClickListener
    //================================================

    override fun onConfirm(timeSlot: TimeSlot) {
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_RESULT_SLOT, timeSlot) })
        finish()
    }

    override fun onCancel() {}

    //================================================
    // Private
    //================================================

    private fun deliverySlotSelected(item: UiTimeSlotItem) {

        viewModel.loyaltyBenefitExpirationDate?.let {
            if (it.isBefore(item.slot.start)) {
                DeliveryAlertDialogFragment.newInstance(viewModel.loyaltyBenefitExpirationItemList(item.slot.start),
                                                        viewModel.loyaltyBenefitAmountExpired(item.slot.start),
                                                        item.slot)
                        .show(supportFragmentManager, "alert")
                return
            }
        }

        setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_RESULT_SLOT, item.slot) })
        finish()
    }
}
