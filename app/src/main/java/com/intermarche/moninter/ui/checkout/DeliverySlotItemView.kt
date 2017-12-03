package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.show

class DeliverySlotItemView(override val view: View, private val callbacks: Callbacks) : ViewHolderDelegate<UiDeliverySlotItem> {

    private val timeSlot = view.findViewById<TextView>(R.id.delivery_slot_picker_time)
    private val timeSlotFees = view.findViewById<TextView>(R.id.delivery_slot_picker_fees)

    override fun bindItem(item: UiDeliverySlotItem) {
        timeSlot.text = item.slotFormatted
        if (item.slot.fees > 0) {
            timeSlotFees.apply {
                text = item.feesFormatted
                show()
            }
        }
        view.setOnClickListener {
            callbacks.onSlotClick(item)
        }
    }

    interface Callbacks {
        fun onSlotClick(item: UiDeliverySlotItem)
    }
}