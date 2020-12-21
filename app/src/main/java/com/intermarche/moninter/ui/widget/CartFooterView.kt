package com.intermarche.moninter.ui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.show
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

    private lateinit var loadingProgress: View
    private lateinit var totalPrice: TextView
    private lateinit var totalProducts: TextView
    private lateinit var nextLabel: TextView
    private lateinit var validateContainer: View
    private lateinit var economies : TextView

    private fun init() {
        inflate(R.layout.cart_footer_view, true)

        loadingProgress = findViewById(R.id.cart_footer_progress)
        totalPrice = findViewById(R.id.cart_footer_total_command)
        totalProducts = findViewById(R.id.cart_footer_total_products)
        nextLabel = findViewById(R.id.cart_footer_next)
        validateContainer = findViewById(R.id.cart_footer_validate)
        economies = findViewById(R.id.cart_footer_economies)
    }


    fun setTotalPrice(price: Double) {
        val priceText = resources.getString(R.string.op_cart_footer_total_price) + " : " + PriceFormatter.format(Locale.getDefault(), currency, price);
        totalPrice.text = priceText
    }


    fun setTotalProducts(count: Int) {
        val productCountText = resources.getString(R.string.op_cart_footer_total_products) + " : " + count
        totalProducts.text = productCountText
    }


    fun setEconomies(ecoPrice: Double) {
        economies.text = if (ecoPrice > 0) {
            resources.getString(R.string.op_cart_footer_total_economies) + " : " + PriceFormatter.format(Locale.getDefault(), currency, ecoPrice);
        } else {
            ""
        }
    }


    fun setNextText(nextText: String) {
        nextLabel.text = nextText
    }


    fun setNextText(nextTextResource: Int, clickAction: (() -> Unit)?) {
        nextLabel.setText(nextTextResource)
        validateContainer.setOnClickListener {
            clickAction?.invoke()
        }
    }

    fun setValid(isValid: Boolean) {
        validateContainer.isEnabled = isValid
        if (isValid) {
            nextLabel.setTextColor(ContextCompat.getColor(context, R.color.cart_footer_enabled))
        } else {
            nextLabel.setTextColor(ContextCompat.getColor(context, R.color.cart_footer_disabled))
        }
    }


    fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            nextLabel.visibility = View.INVISIBLE
            validateContainer.isClickable = false
            loadingProgress.show()
        } else {
            nextLabel.visibility = View.VISIBLE
            validateContainer.isClickable = true
            loadingProgress.go()
        }
    }
}