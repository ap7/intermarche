package com.intermarche.moninter.ui.checkout

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.firstAvailableSlot
import com.intermarche.moninter.domain.store.delivery.firstSlotFormattedDay
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy

class SlotInfoView(view: View, deliveryMethod: DeliveryMethod, onSlotRequested: () -> Unit) {

    private val feesView by unsafeLazy { view.findViewById<ViewGroup>(R.id.delivery_fees) }
    private val feesHeaderView by unsafeLazy { view.findViewById<View>(R.id.delivery_fees_header) }
    private val firstSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_first_slot) }
    private val pickedSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_picked_slot) }

    init {
        view.findViewById<View>(R.id.time_slot_detail).setOnClickListener {
            onSlotRequested()
        }
        deliveryMethod.firstAvailableSlot?.let { slot ->
            firstSlotView.apply {
                text = view.context.getString(R.string.delivery_fragment_slots_first_slot,
                                              deliveryMethod.firstSlotFormattedDay(),
                                              slot.formattedSlot)
                compoundDrawablesRelative[0].tint(view.context.getColorCompat(R.color.accent))
                show()
            }
        }
    }

    fun bindSlot(slot: DeliveryMethod.TimeSlot, fees: List<UiFee>) {
        firstSlotView.hide()
        pickedSlotView.text = pickedSlotView.context.getString(R.string.delivery_fragment_slots_picked_slot,
                                                               slot.start.formatDay(),
                                                               slot.formattedSlot)
        pickedSlotView.show()
        clearFees()
        if (fees.isNotEmpty()) {
            feesHeaderView.show()
            fees.forEach { fee ->
                if (fee.hasLegend()) feesView.addView(R.layout.delivery_methods_fee_expandable).also { ExpandableFeeViewManager(it).bindFee(fee) }
                else feesView.addView(R.layout.delivery_methods_fee).also { FeeViewManager(it).bindFee(fee) }
            }
        }
    }

    fun clear() {
        pickedSlotView.hide()
        pickedSlotView.text = null
        firstSlotView.show()
        clearFees()
    }

    private fun clearFees() {
        feesHeaderView.go()
        feesView.removeAllViews()
    }
}