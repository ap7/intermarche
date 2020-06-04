package com.intermarche.moninter.ui.shared.dialog

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import io.reactivex.CompletableObserver

open class QuantityUpdateViewModel(open val shoppingCart: ShoppingCart, val userSession: UserSession, val tagContext: TagContext) : ViewModel() {
    companion object {
        const val MAXIMUM_ITM_PRODUCTS_COUNT = 244
    }

    fun updateItemQuantity(product: Product, newQuantity: Int, oldQuantity: Int = 0, withSync: Boolean = true, observer: CompletableObserver? = null, offerId: String? = null) {
        tagContext.updateProductQuantity(newQuantity)
        if (observer == null) {
            shoppingCart.addProductIntoCart(product, newQuantity - oldQuantity, withSync, offerId = offerId)
        } else {
            shoppingCart.addProductIntoCartBlocking(product, newQuantity - oldQuantity, observer, offerId)
        }
    }

    fun removeFlashSaleFromShoppingCart(productId: String) {
        shoppingCart[productId]?.apply {
            shoppingCart.addProductIntoCart(product = this.product, units = -this.quantityIncrementCount, withSync = true, offerId = null)
        }
    }

    fun isProductAdditionLimitExceededForProducts(products: List<Product> = emptyList()): Boolean {
        val cartProductsIds = shoppingCart.getItems(ITM).map { it.product.idProduit }
        val shoppingCartProductsCount = cartProductsIds.size
        val numberOfProductsToBeAdded = products.filter { !it.isMarketPlace && !cartProductsIds.contains(it.idProduit) }.size
        return (numberOfProductsToBeAdded + shoppingCartProductsCount) > MAXIMUM_ITM_PRODUCTS_COUNT
    }
    fun getShoppingCartItem(ean13: String, offerId: String?=null): Item? = if (offerId == null) shoppingCart[ean13] else shoppingCart[ean13, offerId]

}
