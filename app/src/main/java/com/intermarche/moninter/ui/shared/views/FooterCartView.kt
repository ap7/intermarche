package com.intermarche.moninter.ui.shared.views

import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.constraintlayout.widget.Group
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.go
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
        if (isDisplayingCartSummary) cartSummaryView.show() else cartSummaryView.hide()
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
        view.go()
    }

    fun show() {
        view.show(animated = true)
    }

    fun update(price: String, count: String) {
        itemCountView.wording = count
        priceView.wording = price
    }

    fun setButtonText(@StringRes res: Int) {
        button.text = view.context.getString(res)
    }
}
