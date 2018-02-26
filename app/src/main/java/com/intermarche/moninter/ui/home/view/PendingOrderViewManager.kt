package com.intermarche.moninter.ui.home.view

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.UiPendingOrder
import com.intermarche.moninter.utils.bindView

class PendingOrderViewManager(private val view: View,
                              private val onOrderClicked: (UiPendingOrder) -> Unit) {

    private val pickupTimeView by view.bindView<TextView>(R.id.home_pending_order_time_slot)
    private val orderStatusView by view.bindView<TextView>(R.id.home_pending_order_status)
    private val accessModeImageView by view.bindView<ImageView>(R.id.home_pending_order_image)

    fun bindOrder(order: UiPendingOrder) {
        pickupTimeView.text = order.pickUpDateTime
        orderStatusView.text = order.status
        view.setOnClickListener { onOrderClicked(order) }
        accessModeImageView.setImageResource(order.accessModeImageRes)

        show()
    }

    private fun show() {
        view.visibility = View.VISIBLE
    }

    fun hide() {
        view.visibility = View.GONE
    }
}