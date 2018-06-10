package com.intermarche.moninter.ui.checkout

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

class SlotInfoView(view: View, accessMode: Store.AccessMode, slot: TimeSlotInfo, onSlotRequested: () -> Unit) {

    private val feesView by unsafeLazy { view.findViewById<ViewGroup>(R.id.delivery_fees) }
    private val feesHeaderView by unsafeLazy { view.findViewById<View>(R.id.delivery_fees_header) }
    private val pickedSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_picked_slot) }

    init {
        view.apply {
            findViewById<View>(R.id.time_slot_detail).setOnClickListener {
                onSlotRequested()
            }
            findViewById<TextView>(R.id.delivery_access_mode_title).text = accessMode.toLabel(AndroidResources(view.context))
            view.findViewById<ImageView>(R.id.delivery_access_mode_icon).setImageResource(accessMode.toImageRes())
        }
        bindSlot(slot.timeSlot, slot.fees)
    }

    fun bindSlot(slot: DeliveryMethod.TimeSlot, fees: List<UiFee>) {

        pickedSlotView.text = pickedSlotView.context.getString(R.string.checkout_recap_slots_picked_slot,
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
        clearFees()
    }

    private fun clearFees() {
        feesHeaderView.go()
        feesView.removeAllViews()
    }
}