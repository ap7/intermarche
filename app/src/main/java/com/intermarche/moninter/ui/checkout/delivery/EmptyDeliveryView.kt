package com.intermarche.moninter.ui.checkout.delivery

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.DeliveryMethodAvailabilityStatus
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class EmptyDeliveryView(private val view: View, imageRes: Int, val availabilityStatus: DeliveryMethodAvailabilityStatus) {

    init {
        view.findViewById<ImageView>(R.id.delivery_empty_image).setImageResource(imageRes)
        view.findViewById<TextView>(R.id.delivery_empty_title).wording = availabilityStatus.getMessage(view.context)
        availabilityStatus.getDescription(view.context)?.let {
            view.findViewById<TextView>(R.id.delivery_empty_desc).wording = it
        } ?: kotlin.run {
            view.findViewById<TextView>(R.id.delivery_empty_desc).go()
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}
