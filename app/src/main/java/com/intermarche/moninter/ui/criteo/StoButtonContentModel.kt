package com.intermarche.moninter.ui.criteo

import com.criteo.storetailsdk.view.models.StoButtonContent
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product

data class StoButtonContentModel(
    val itemShoppingCart: Item?,
    val product: Product?,
    val stoButtonContent: StoButtonContent
)
