package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.firstAvailableSlot
import com.intermarche.moninter.domain.checkout.firstSlotFormattedDay
import com.intermarche.moninter.domain.checkout.formatDay
import com.intermarche.moninter.domain.checkout.formattedSlot
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy

class SlotViewManager(private val view: View, deliveryMethod: DeliveryMethod, onSlotRequested: () -> Unit) {

    private val firstSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_first_slot) }
    private val pickedSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_picked_slot) }

    init {
        view.setOnClickListener {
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

    fun bindSlot(slot: DeliveryMethod.TimeSlot) {
        firstSlotView.hide()
        pickedSlotView.text = view.context.getString(R.string.delivery_fragment_slots_picked_slot,
                                                     slot.date.formatDay(),
                                                     slot.formattedSlot)
        pickedSlotView.show()
    }

    fun clear() {
        pickedSlotView.hide()
        pickedSlotView.text = null
        firstSlotView.show()
    }
}