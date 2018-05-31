package com.intermarche.moninter.ui.checkout

import android.support.constraint.Group
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.unsafeLazy

open class DeliveryTabViewManager(private val view: View,
                                  private val slotInfoView: SlotInfoView,
                                  protected val emptyView: EmptyDeliveryView,
                                  private val storeInfoViewManager: StoreInfoViewManager? = null) {

    protected val subtitleView by unsafeLazy { view.findViewById<TextView>(R.id.delivery_title) }
    protected val filledViewGroup by unsafeLazy { view.findViewById<Group>(R.id.delivery_filled_view_group) }

    fun setSubtitle(subtitle: String) {
        subtitleView.text = subtitle
    }

    fun bindStore(store: Store) {
        storeInfoViewManager?.bindStore(store)
    }

    fun bindSlot(timeSlot: DeliveryMethod.TimeSlot, fees: List<UiFee>) {
        slotInfoView.bindSlot(timeSlot, fees)
    }

    fun clearSlotView() {
        slotInfoView.clear()
    }

    fun showEmptyView() {
        filledViewGroup.go()
        emptyView.show()
    }
}