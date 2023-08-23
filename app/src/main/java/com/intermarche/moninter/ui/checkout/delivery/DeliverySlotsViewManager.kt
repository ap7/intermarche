package com.intermarche.moninter.ui.checkout.delivery

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.unsafeLazy

open class DeliverySlotsViewManager(
    private val view: View,
    private val timeSlotView: TimeSlotsView,
    protected val emptyView: View,
) {

    private val slotPickerList: RecyclerView by unsafeLazy { view.findViewById<RecyclerView>(R.id.time_slot_picker_list) }

    fun showEmptyView() {
        slotPickerList.go()
        emptyView.show()
    }

    fun showTimeSlots() {
        slotPickerList.show()
        emptyView.go()
    }

    fun updateSelected(slotId: Int?) {
        timeSlotView.updateSelected(slotId)
    }

    fun onResume() {
        timeSlotView.onResume()
    }
}
