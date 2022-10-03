package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.utils.now

object Data {
    private val productData = com.intermarche.moninter.domain.product.Data()
    val cartItem = ShoppingCart.Item(
        product = productData.puProduct,
        quantityIncrementCount = 2,
        acceptsSubstitution = true,
        isSynced = true
    )

    val cartSnapshot = CartSnapshot(
        lastSyncDate = now(),
        syncedItems = listOf(
            SnapshotItem("ean1", "privateData", true, 2, 100.0, comment = ""),
            SnapshotItem("ean2", "privateData", true, 1, 75.0, comment = "")
        ),
        price = 175.0, detailsPaniers = null,
        acceptSubstitution = true
    )
}
