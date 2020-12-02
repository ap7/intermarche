package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.inflate
import kotlinx.android.synthetic.main.cart_footer_view.view.*
import java.util.Locale

class CartFooterView : FrameLayout {


    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }

    private fun init() {
        inflate(R.layout.cart_footer_view, true)
    }

    fun setTotalPrice(price: Double) {
        val priceText = resources.getString(R.string.op_cart_footer_total_price) + " : " + PriceFormatter.format(Locale.getDefault(), currency, price);
        cart_footer_total_command.text = priceText
    }

    fun setTotalProducts(count: Int) {
        val productCountText = resources.getString(R.string.op_cart_footer_total_products) + " : " + count
        cart_footer_total_products.text = productCountText
    }

    fun setEconomies(ecoPrice: Double) {
        cart_footer_economies.text = if (ecoPrice > 0) {
            resources.getString(R.string.op_cart_footer_total_economies) + " : " + PriceFormatter.format(Locale.getDefault(), currency, ecoPrice);
        } else { "" }
    }

    fun setNextText(nextText: String){
        cart_footer_next.text = nextText
    }

    fun setNextText(nextTextResource: Int, clickAction: (() -> Unit)?) {
        cart_footer_next.setText(nextTextResource)
        cart_footer_next.setOnClickListener {
            clickAction?.invoke()
        }
    }

    fun setValid(isValid: Boolean) {
        cart_footer_next.isEnabled = isValid
        if (isValid) {
            cart_footer_next.setTextColor(ContextCompat.getColor(context, R.color.cart_footer_enabled))
        } else {
            cart_footer_next.setTextColor(ContextCompat.getColor(context, R.color.cart_footer_disabled))
        }
    }
}