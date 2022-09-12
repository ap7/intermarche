package com.intermarche.moninter.domain.cart

object Data {
    private val productData = com.intermarche.moninter.domain.product.Data()
    val cartItem = ShoppingCart.Item(
        product = productData.puProduct,
        quantityIncrementCount = 2,
        acceptsSubstitution = true,
        isSynced = true
    )
}
