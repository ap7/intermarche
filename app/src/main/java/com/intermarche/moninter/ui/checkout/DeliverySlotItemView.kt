package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class DeliverySlotItemView(override val view: View, private val callbacks: Callbacks) : ViewHolderDelegate<UiDeliverySlotItem> {

    private val timeSlotView = view.findViewById<TextView>(R.id.delivery_slot_picker_time)
    private val timeSlotFeesView = view.findViewById<TextView>(R.id.delivery_slot_picker_fees)

    override fun bindItem(item: UiDeliverySlotItem) {
        timeSlotView.text = item.label
        if (item.slot.fees > 0) {
            timeSlotFeesView.apply {
                text = item.fees
                show()
            }
        } else {
            timeSlotFeesView.go()
        }
        view.setOnClickListener {
            callbacks.onSlotClick(item)
        }
    }

    interface Callbacks {
        fun onSlotClick(item: UiDeliverySlotItem)
    }
}