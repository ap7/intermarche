package com.intermarche.moninter.ui.home.view

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.home.UiPendingOrder
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class PendingOrderViewManager(private val view: View,
                              private val onOrderClicked: (OrderPlaced) -> Unit) {

    private val pickupTimeView by view.bindView<TextView>(R.id.home_pending_order_time_slot)
    private val orderStatusView by view.bindView<TextView>(R.id.home_pending_order_status)
    private val accessModeImageView by view.bindView<ImageView>(R.id.home_pending_order_image)

    fun bindOrder(uiOrder: UiPendingOrder) {
        pickupTimeView.text = uiOrder.pickUpDateTime
        orderStatusView.text = uiOrder.status
        view.setOnClickListener { onOrderClicked(uiOrder.order) }
        accessModeImageView.setImageResource(uiOrder.accessModeImageRes)

        show()
    }

    private fun show() {
        view.show(animated = true)
    }

    fun hide() {
        view.hide(animated = true)
    }
}