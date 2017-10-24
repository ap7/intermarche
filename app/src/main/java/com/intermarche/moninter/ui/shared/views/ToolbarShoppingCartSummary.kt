package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.RouterActivity
import com.intermarche.moninter.ui.cart.ShoppingCartActivity
import com.intermarche.moninter.utils.activityContext

class ToolbarShoppingCartSummary : TextView {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr)
    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes)

    init {
        setOnClickListener {
            context.activityContext?.let { RouterActivity.goTo(it, ShoppingCartActivity.createIntent(it)) }
        }
    }

    fun update(price: String, count: Int) {
        text = context.getString(R.string.shopping_cart_price_format, price, count)
    }
}
