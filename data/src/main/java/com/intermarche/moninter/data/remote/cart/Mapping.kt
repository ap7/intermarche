package com.intermarche.moninter.data.remote.cart

import com.intermarche.moninter.data.remote.cart.NetworkShoppingCartSyncer.SynchronizedItems.Empty
import com.intermarche.moninter.data.remote.cart.NetworkShoppingCartSyncer.SynchronizedItems.FullFilledSynchronizedItems
import com.intermarche.moninter.data.remote.product.toProduct
import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.domain.ShoppingCart
import com.intermarche.moninter.domain.ShoppingCartEventRepository.Event
import org.threeten.bp.LocalDateTime
import org.threeten.bp.format.DateTimeFormatter

// Event
fun Event.toJson() = ShoppingCartSynchronizeRequest.EventJson(
        ShoppingCartSynchronizeRequest.EventJson.ProductJson(
                productId,
                productPrivateData,
                date.toJson()),
        quantityDiff)

// Cart Items
fun NetworkShoppingCartSyncer.SynchronizedItems.toJson() = when (this) {
    is Empty -> null
    is FullFilledSynchronizedItems -> {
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

fun LocalDateTime.toJson() = format(DateTimeFormatter.ISO_DATE_TIME)

