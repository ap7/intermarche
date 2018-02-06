package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.utils.activityContext
import com.intermarche.moninter.utils.bindView

class ToolbarShoppingCartSummary : FrameLayout {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    private val priceView by bindView<TextView>(R.id.cart_summary_price)
    private val itemCountView by bindView<TextView>(R.id.cart_summary_item_count)

    init {
        setOnClickListener {
            context.activityContext?.let { RouterActivity.goTo(it, ShoppingCartActivity.createIntent(it)) }
        }
    }

    fun update(price: String, count: Int) {
        itemCountView.text = "$count"
        priceView.text = price
    }
}
