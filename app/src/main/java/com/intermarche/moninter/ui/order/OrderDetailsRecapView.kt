package com.intermarche.moninter.ui.order

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate

class OrderDetailsRecapView(override val view: View) : ViewHolderDelegate<UiOrderDetailsRecap> {
    private val pickupDateTimeView = view.findViewById<TextView>(R.id.order_detail_slot)
    private val accessModeImageView = view.findViewById<ImageView>(R.id.order_detail_access_mode_img)
    private val accessModeLabelView = view.findViewById<TextView>(R.id.order_detail_access_mode_label)

    private val storeLabelView = view.findViewById<TextView>(R.id.order_detail_store_label)

    private val paymentLabelView = view.findViewById<TextView>(R.id.order_detail_cart_payment)
    private val cartRecapView = view.findViewById<TextView>(R.id.order_detail_cart_recap)

    override fun bindItem(item: UiOrderDetailsRecap) {
        pickupDateTimeView.text = item.pickUpDateTime
        accessModeImageView.setImageResource(item.accessModeImageRes)
        accessModeLabelView.text = item.accessModeLabel
        storeLabelView.text = item.storeLabel
        paymentLabelView.text = item.paymentLabel
        cartRecapView.text = item.cartDetails
    }
}