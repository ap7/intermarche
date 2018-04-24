package com.intermarche.moninter.ui.checkout.drive24

import android.view.View
import com.intermarche.moninter.ui.checkout.DeliveryTabViewManager
import com.intermarche.moninter.ui.checkout.EmptyDeliveryView
import com.intermarche.moninter.ui.checkout.SlotInfoView
import com.intermarche.moninter.ui.checkout.drive24.cumbersome.CumbersomeViewManager
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.utils.go

class DeliveryTabDrive24ViewManager(view: View,
                                    slotInfoView: SlotInfoView,
                                    emptyView: EmptyDeliveryView,
                                    storeInfoViewManager: StoreInfoViewManager? = null,
                                    val cumbersomeViewManager: CumbersomeViewManager) : DeliveryTabViewManager(view,
                                                                                                                       slotInfoView,
                                                                                                                       emptyView,
                                                                                                                       storeInfoViewManager) {

    init {
        /*subtitleView.text
        filledViewGroup.requestLayout()*/
    }

    fun showCumbersomeView() {
        filledViewGroup.go()
        emptyView.hide()
        cumbersomeViewManager.show()

    }
}