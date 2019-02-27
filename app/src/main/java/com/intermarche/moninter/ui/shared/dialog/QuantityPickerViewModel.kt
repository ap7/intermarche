package com.intermarche.moninter.ui.shared.dialog

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product

open class QuantityPickerViewModel(open val shoppingCart: ShoppingCart) : ViewModel() {
    fun updateItemQuantity(product: Product, newQuantity: Int, oldQuantity: Int = 0) {
        shoppingCart.addOrUpdate(product, newQuantity - oldQuantity)
    }
}