package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.show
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

    lateinit var titleLabel: TextView
    lateinit var priceLabel: TextView
    lateinit var productCountLabel: TextView
    lateinit var cartPositionLabel: TextView

    fun init() {
        orientation = VERTICAL
        inflate(R.layout.cart_header, true)
        titleLabel = findViewById(R.id.cart_header_title)
        priceLabel = findViewById(R.id.cart_header_price)
        productCountLabel = findViewById(R.id.cart_header_size)
        cartPositionLabel = findViewById(R.id.cart_header_cart_number)
    }

    fun setTitle(title: String) {
        titleLabel.text = title
    }

    fun setPrice(price: Double) {
        priceLabel.text = PriceFormatter.format(Locale.getDefault(), currency, price)
    }

    fun setPrice(price: String) {
        priceLabel.text = price
    }

    fun setCartNumber(position: Int, totalCarts: Int) {
        if (totalCarts == 0) {
            cartPositionLabel.go()
        } else {
            cartPositionLabel.show()
            cartPositionLabel.text = resources.getString(R.string.op_cart_header_cart_number) + "$position/$totalCarts"
        }
    }

    fun setTotalProducts(products: Int) {
        productCountLabel.text = resources.getString(R.string.op_cart_header_product_number) + products
    }

}