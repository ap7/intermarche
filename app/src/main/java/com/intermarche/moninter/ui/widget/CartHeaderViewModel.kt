package com.intermarche.moninter.ui.widget

import android.content.Context
import android.view.View
import android.widget.PopupMenu
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

data class CartHeaderViewModel(
        val sellerId: String,
        val sellerName: String,
        val cartNumber: Int,
        val cartsCount: Int,
        val productCount: Int,
        val price: Double,
        private val clearCart: ((String, String) -> Unit)?
) : AutobindedViewModel {
    override val layout = R.layout.cart_header
    override val variable = BR.viewModel

    val priceFormatted = PriceFormatter.format(Locale.getDefault(), currency, price)
    val cartNumberVisible = cartsCount > 1

    val productCountTextRes: Int = R.plurals.op_cart_header_product_number
    val productCountArgs = arrayOf(productCount)

    val deleteCartVisible get() = clearCart != null

    fun onClickDeleteCart(view: View?) {
        val headerMenu = createMenu(view)
        headerMenu.show()
    }

    fun getHeaderSellerName(context: Context) = if (sellerId == ITM_SELLER_ID) {
        context.resources.getString(R.string.op_cart_header_title, sellerName)
    } else {
        sellerName
    }

    private fun createMenu(view: View?): PopupMenu {
        return PopupMenu(view?.context, view).apply {
            setOnMenuItemClickListener { menuItem ->
                when (menuItem?.itemId) {
                    id.empty_shop_cart -> {
                        clearCart?.invoke(sellerId, sellerName)
                        true
                    }
                    else -> false
                }
            }
            inflate(R.menu.cart_header_more_menu)
        }
    }
}

