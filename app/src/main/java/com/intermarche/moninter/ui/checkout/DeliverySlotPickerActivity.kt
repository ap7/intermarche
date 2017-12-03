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
import org.parceler.Parcels
import javax.inject.Inject

class DeliverySlotPickerActivity : BaseActivity(R.layout.delivery_slot_picker_activity) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<DeliverySlotPickerActivity>()
        const val SLOT_PICKER_REQUEST_CODE = 1
        const val ARG_SLOT = "EXTRA_SLOT"
        const val EXTRA_DELIVERY_METHOD = "EXTRA_DELIVERY_METHOD"
    }

    @Inject lateinit var viewModel: CheckoutViewModel

    private lateinit var deliveryMethod: Store.AccessMode

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.checkoutComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        intent.extras.getString(EXTRA_DELIVERY_METHOD)?.let {
            deliveryMethod = Store.AccessMode.fromValue(it)!!
        } ?: throw IllegalArgumentException("Delivery method must be passed to ${this::class.java.canonicalName}")

        rootView.let {
            DeliverySlotView(it.findViewById(R.id.delivery_slot_picker_list),
                             viewModel.deliveryMethods[deliveryMethod]!!.daysList,
                             this::deliverySlotSelected)
        }
    }

    private fun deliverySlotSelected(item: UiDeliverySlotItem) {
        setResult(Activity.RESULT_OK, Intent().apply { putExtra(ARG_SLOT, Parcels.wrap(item.slot)) })
        finish()
    }
}