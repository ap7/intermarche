package com.intermarche.moninter.ui.cart

import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class FooterCartView(private val view: ViewGroup,
                     validateCart: () -> Unit) {

    private val itemCountView: TextView
    private val priceView: TextView

    init {
        view.findViewById<Button>(R.id.footer_button).setOnClickListener { validateCart() }
        itemCountView = view.findViewById<TextView>(R.id.footer_count_items)
        priceView = view.findViewById<TextView>(R.id.footer_price)
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun update(price: String, count: String) {
        itemCountView.text = count
        priceView.text = price
    }
}
