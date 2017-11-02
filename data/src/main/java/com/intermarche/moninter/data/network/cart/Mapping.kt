package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer.SynchronizedItems.Empty
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.format.DateTimeFormatter

// Event
fun Event.toJson() = ShoppingCartSynchronizeRequest.EventJson(
        productId,
        productPrivateData,
        date.toJson(),
        quantityDiff)

// Cart Items
fun NetworkShoppingCartSyncer.SynchronizedItems.toJson() = when (this) {
    is Empty -> null
    is FilledSynchronizedItems -> {
        ShoppingCartSynchronizeRequest.ShoppingCartJson(
                lastSynchronizedDate = lastSynchronizedDateTime.toJson(),
                products = items.map { it.toJson() }
        )
    }
}

// Item
fun ShoppingCart.Item.toJson() = ShoppingCartSynchronizeRequest.ShoppingCartJson.ItemJson(
        product.toJson(),
        quantity)

fun ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson.toProduct() = product.toProduct()

// Product
fun Product.toJson() = ShoppingCartSynchronizeRequest.ShoppingCartJson.ItemJson.ProductJson(
        ean13,
        privateData
)

fun LocalDateTime.toJson() = atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)!!

