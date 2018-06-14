package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.unsafeLazy

class SlotInfoView(view: View, accessMode: AccessMode, timeSlot: TimeSlot, onSlotRequested: () -> Unit) {

    private val pickedSlotView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_picked_slot) }

    init {
        view.apply {
            setOnClickListener {
                onSlotRequested()
            }
            findViewById<TextView>(R.id.delivery_access_mode_title).text = accessMode.toLabel(AndroidResources(view.context))
            view.findViewById<ImageView>(R.id.delivery_access_mode_icon).setImageResource(accessMode.toImageRes())
        }
        pickedSlotView.text = pickedSlotView.context.getString(R.string.checkout_recap_slots_picked_slot,
                                                               timeSlot.start.formatDay(),
                                                               timeSlot.formattedSlot)
    }
}