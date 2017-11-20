package com.intermarche.moninter.ui.cart

import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class FooterCartView(private val view: ViewGroup,
                     validateCart: () -> Unit) {

    init {
        view.apply {
            findViewById<Button>(R.id.footer_button).setOnClickListener { validateCart() }
        }
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun update(price: String, count: String) {
        view.findViewById<TextView>(R.id.footer_count_items).text = count
        view.findViewById<TextView>(R.id.footer_price).text = price
    }
}
