package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toJavaArrayList

object Data {
    private val productData = com.intermarche.moninter.domain.product.Data()
    val cartItem = ShoppingCart.Item(
        product = productData.puProduct,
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

    val item = com.intermarche.moninter.domain.product.Data().puProduct.copy(idProduit = "ean3")
        .toItem(quantity = 1) // Normal product, will be kept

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

    val cartEvent = with(productData.puProduct) {
        CartEvent(
            id = 1234,
            productId = idProduit,
            productPrivateData = null,
            quantityDiff = 1,
            needsValorization = false,
            acceptsSubstitution = true,
            date = now(),
            type = CartEventType.QUANTITY,
            comment = "",
            offerId = null,
            quantityCount = 2,
            itemId = itemId,
            itemParentId = itemParentId,
            catalog = CatalogType.PDV,
            sellerId = ITM_SELLER_ID,
            lastQuantity = 1,
        )
    }
}
