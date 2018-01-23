package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.format.DateTimeFormatter

// Event
internal fun Event.toJson() = EventJson(
        productId,
        productPrivateData,
        date.toJson(),
        quantityDiff)

// Cart Items
internal fun ShoppingCartSyncer.SynchronizedItems.toJson() = when (this) {
    is ShoppingCartSyncer.SynchronizedItems.Empty -> null
    is FilledSynchronizedItems -> {
        LastSynchronizedShoppingCartJson(
                lastSynchronizedDate = lastSynchronizedDateTime.toJson(),
                products = items.map { it.toJson() }
        )
    }
}

// Item
internal fun ShoppingCart.Item.toJson() = LastSynchronizedShoppingCartJson.ItemJson(
        product.toJson(),
        quantity)

// Product
internal fun Product.toJson() = LastSynchronizedShoppingCartJson.ItemJson.ProductJson(
        ean13,
        privateData
)

internal fun LocalDateTime.toJson(): String = atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

