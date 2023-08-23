package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME

val itmCartFixture = SynchronizedItems.Cart(
    cartId = null,
    lotProductsList = emptyList(),
    animations = emptyList(),
    valorization = null,
    items = emptyList(),
    acceptsSubstitution = true,
    cartType = SynchronizedItems.CartType.PDV,
    amount = 50.0,
    numberItems = 0,
    seller = SynchronizedItems.CartSeller(
        id = ITM_SELLER_ID,
        name = ITM_SELLER_NAME,
        amount = 0.0,
    ),
    conflict = null,
    delivery = null,
    volume = 0.0,
)
