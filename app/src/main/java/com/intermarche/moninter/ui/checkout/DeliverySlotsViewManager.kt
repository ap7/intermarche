package com.intermarche.moninter.ui.checkout

import android.support.constraint.Group
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.unsafeLazy

open class DeliverySlotsViewManager(private val view: View,
                                    private val timeSlotView: TimeSlotsView,
                                    protected val emptyView: EmptyDeliveryView) {

    var cumbersomeViewManager: CumbersomeViewManager? = null

    private val filledViewGroup: Group by unsafeLazy { view.findViewById<Group>(R.id.delivery_filled_view_group) }

    fun showEmptyView() {
        filledViewGroup.go()
        emptyView.show()
    }

    fun showCumbersomeView() {
        filledViewGroup.go()
        emptyView.hide()
        cumbersomeViewManager?.show()
    }

    fun hideCumbersomeView() {
        cumbersomeViewManager?.hide()
    }
}