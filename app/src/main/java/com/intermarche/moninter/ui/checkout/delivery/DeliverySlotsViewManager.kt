package com.intermarche.moninter.ui.checkout.delivery

import androidx.recyclerview.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.unsafeLazy

open class DeliverySlotsViewManager(private val view: View,
                                    private val timeSlotView: TimeSlotsView,
                                    protected val emptyView: EmptyDeliveryView) {

    var cumbersomeViewManager: CumbersomeViewManager? = null

    private val slotPickerList: RecyclerView by unsafeLazy { view.findViewById<RecyclerView>(R.id.time_slot_picker_list) }

    fun showEmptyView() {
        slotPickerList.go()
        emptyView.show()
    }

    fun showCumbersomeView() {
        slotPickerList.go()
        emptyView.hide()
        cumbersomeViewManager?.show()
    }

    fun hideCumbersomeView() {
        cumbersomeViewManager?.hide()
    }

    fun updateSelected(slotId: Int?) {
        timeSlotView.updateSelected(slotId)
    }

    fun onResume() {
        timeSlotView.onResume()
    }
}
