package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.legacyPuFixture
import com.intermarche.moninter.domain.product.productFixture

val itemFixture = ShoppingCart.Item(
    product = productFixture.legacyPuFixture(),
    quantityIncrementCount = 1,
    acceptsSubstitution = true,
    isSynced = true,
    price = 7.43,
)

fun ShoppingCart.Item.productFixture(product: Product) = copy(
    product = product,
)
