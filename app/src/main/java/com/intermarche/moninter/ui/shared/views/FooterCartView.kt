package com.intermarche.moninter.ui.shared.views

import android.support.constraint.Group
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show

class FooterCartView(private val view: ViewGroup,
                     actionNameResource: Int,
                     val isDisplayingCartSummary: Boolean = true,
                     actionCart: () -> Unit) {

    private val itemCountView = view.findViewById<TextView>(R.id.footer_count_items)
    private val priceView = view.findViewById<TextView>(R.id.footer_price)
    private val cartSummaryView = view.findViewById<Group>(R.id.footer_cart_summary)

    init {
        if (isDisplayingCartSummary) showCartSummary() else hideCartSummary()
    }

    private val button = view.findViewById<LoadingButton>(R.id.footer_button).apply {
        setOnClickListener { actionCart() }
        setText(actionNameResource)
    }

    fun startLoading() {
        button.startAnimation()
    }

    fun stopLoading() {
        button.revertAnimation()
    }

    fun hide() {
        view.hide(animated = true)
    }

    fun show() {
        view.show(animated = true)
    }

    fun hideCartSummary() = cartSummaryView.hide()

    fun showCartSummary() = cartSummaryView.show()

    fun update(price: String, count: String) {
        itemCountView.text = count
        priceView.text = price
    }
}
