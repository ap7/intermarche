package com.intermarche.moninter.ui.widget

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.cart_header.view.*
import java.util.Locale

class CartHeaderView : LinearLayout {

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }


    fun init() {
        orientation = VERTICAL
        inflate(R.layout.cart_header, true)
    }

    fun setTitle(title: String) {
        cart_header_title.text = title
    }

    fun setPrice(price: Double) {
        cart_header_price.text = PriceFormatter.format(Locale.getDefault(), currency, price)
    }

    fun setPrice(price: String) {
        cart_header_price.text = price
    }

    fun setCartNumber(position: Int, totalCarts: Int) {
        if (totalCarts == 0) {
            cart_header_cart_number.go()
        } else {
            cart_header_cart_number.show()
            cart_header_cart_number.text = resources.getString(R.string.op_cart_header_cart_number) + "$position/$totalCarts"
        }
    }

    fun setTotalProducts(products: Int) {
        cart_header_size.text = resources.getString(R.string.op_cart_header_product_number) + products
    }

}