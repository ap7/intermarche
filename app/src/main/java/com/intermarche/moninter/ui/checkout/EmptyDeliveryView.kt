package com.intermarche.moninter.ui.checkout

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class EmptyDeliveryView(private val view: View, imageRes: Int, minAmountLabel: String) {

    init {
        view.findViewById<ImageView>(R.id.delivery_empty_image).apply { setImageResource(imageRes) }
        view.findViewById<TextView>(R.id.delivery_empty_title).apply {
            val string: String = context.getString(R.string.delivery_empty_state_title, minAmountLabel)
            text = string
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }
}