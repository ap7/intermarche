package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import javax.inject.Inject

class DeliverySlotPickerActivity : BaseActivity(R.layout.delivery_slot_picker_activity) {

    companion object {
        fun createIntent(source: Activity, deliveryMethod: Store.AccessMode) = source.intentFor<DeliverySlotPickerActivity>()
                .apply {
                    putExtra(ARG_DELIVERY_METHOD, deliveryMethod.value)
                }

        private const val ARG_DELIVERY_METHOD = "ARG_DELIVERY_METHOD"
        const val EXTRA_RESULT_SLOT = "EXTRA_RESULT_SLOT"
    }

    @Inject lateinit var viewModel: CheckoutViewModel

    private lateinit var deliveryMethod: Store.AccessMode

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.extras.getString(ARG_DELIVERY_METHOD)?.let {
            deliveryMethod = Store.AccessMode.fromValue(it)!!
        } ?: throw IllegalStateException("Delivery method must be passed to ${this::class.java.canonicalName}")

        DeliverySlotsView(rootView.findViewById(R.id.delivery_slot_picker_list),
                          viewModel.deliveryMethods[deliveryMethod]!!.daysList,
                          viewModel.loyaltyBenefitExpirationDate,
                          this::deliverySlotSelected)
    }

    private fun deliverySlotSelected(item: UiDeliverySlotItem) {
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(EXTRA_RESULT_SLOT, item.slot) })
        finish()
    }

    override fun onSupportNavigateUp() = finish().let { true }
}