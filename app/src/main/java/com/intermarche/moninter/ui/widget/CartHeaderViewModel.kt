package com.intermarche.moninter.ui.widget

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.*

data class CartHeaderViewModel(
        val sellerId: String,
        val sellerName: String,
        val cartNumber: Int,
        val cartsCount: Int,
        val productCount: Int,
        val price: Double,
        private val clearCart: ((String) -> Unit)?
): AutobindedViewModel {
    override val layout = R.layout.cart_header
    override val variable = BR.viewModel

    val priceFormatted = PriceFormatter.format(Locale.getDefault(), currency, price)
    val cartNumberVisible = cartsCount > 1

    val productCountTextRes: Int = R.plurals.op_cart_header_product_number
    val productCountAgrs = arrayOf(productCount)

    val deleteCartVisible get() = clearCart != null
    fun onClickDeleteCart(view: View?) {
        clearCart?.invoke(sellerId)
    }
}

