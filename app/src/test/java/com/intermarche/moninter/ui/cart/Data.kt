package com.intermarche.moninter.ui.cart

import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toJavaArrayList

object Data {
    private val product = com.intermarche.moninter.ui.product.Data.Domain().product
    val cartItem = ShoppingCart.Item(
        product = product,
        quantityIncrementCount = 2,
        acceptsSubstitution = true,
        isSynced = true,
    )

    val cartSnapshot = CartSnapshot(
        lastSyncDate = now(),
        syncedItems = listOf(
            SnapshotItem("ean1", "privateData", true, 2, 100.0, comment = ""),
            SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = ""),
        ),
        price = 175.0,
        detailsPaniers = null,
        acceptSubstitution = true,
    )

    val item = product.copy(idProduit = "ean3").toItem(quantity = 1) // Normal product, will be kept

    val filledSynchronizedItems = SynchronizedItems.FilledSynchronizedItems(
        lastSynchronizedDateTime = now(),
        items = listOf(item).toJavaArrayList(),
        totalLoyaltyCardBenefit = 1.0,
        acceptsSubstitution = true,
        totalDiscount = 2.0,
        amount = 3.0,
        itemsCount = 1,
        animations = emptyList(),
        collectors = emptyList(),
        conflict = mock(),
    )

    val itmCart = SynchronizedItems.Cart(
        cartId = "1234",
        lotProductsList = null,
        animations = null,
        valorization = null,
        items = listOf(item),
        acceptsSubstitution = true,
        cartType = SynchronizedItems.CartType.PDV,
        amount = 12.3,
        numberItems = 1,
        seller = SynchronizedItems.CartSeller(
            id = ITM_SELLER_ID,
            name = ITM_SELLER_NAME,
            amount = null,
        ),
        conflict = null,
        delivery = null,
        volume = 0.0,
    )
    val mkpCart = itmCart.copy(
        cartId = "5678",
        seller = SynchronizedItems.CartSeller(
            id = "2000",
            name = "Marchand Test",
            amount = null,
        ),
        acceptsSubstitution = false,
    )
}

fun Product.toItem(
    quantity: Int = 1,
    acceptsSubstitution: Boolean = true,
    isSynced: Boolean = false,
    price: Double = this.computePrice(quantity),
) = ShoppingCart.Item(this, quantity, acceptsSubstitution, isSynced, price)
