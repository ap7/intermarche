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
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.setCompoundDrawables
import com.intermarche.moninter.utils.show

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

    fun update(model: Model) {
        when (model) {
            is Model.FilledCart -> displayFilledCart(model.price, model.productCount)
            is Model.UnavailableCart -> displayUnavailableCart()
            is Model.EmptyCart -> displayEmptyCart()
        }
    }

    private fun displayFilledCart(price: String, count: Int) {
        itemCountView.apply {
            text = "$count"
            show()
        }
        priceView.apply {
            text = price
            setCompoundDrawables(top = R.drawable.ic_cart_summary)
            show()
        }
    }

    private fun displayUnavailableCart() {
        itemCountView.hide()
        priceView.apply {
            setText(R.string.shopping_cart_summary_empty)
            setCompoundDrawables(top = R.drawable.ic_cart_summary_unavailable)
            show()
        }
    }

    private fun displayEmptyCart() {
        itemCountView.hide()
        priceView.apply {
            setText(R.string.shopping_cart_summary_empty)
            setCompoundDrawables(top = R.drawable.ic_cart_summary)
            show()
        }
    }

    sealed class Model {
        class EmptyCart : Model()
        class UnavailableCart : Model()
        class FilledCart(val price: String, val productCount: Int) : Model()
    }
}
