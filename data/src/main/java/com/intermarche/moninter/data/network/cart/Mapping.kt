package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.toList
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.format.DateTimeFormatter

// Event
fun Event.toJson() = EventJson(
        productId,
        productPrivateData,
        date.toJson(),
        quantityDiff)

// Cart Items
fun ShoppingCartSyncer.SynchronizedItems.toJson() = when (this) {
    is ShoppingCartSyncer.SynchronizedItems.Empty -> null
    is FilledSynchronizedItems -> {
        LastSynchronizedShoppingCartJson(
                lastSynchronizedDate = lastSynchronizedDateTime.toJson(),
                products = items.map { it.toJson() }
        )
    }
}

// Item
fun ShoppingCart.Item.toJson() = LastSynchronizedShoppingCartJson.ItemJson(
        product.toJson(),
        quantity)

fun ShoppingCartSynchronizeResponse.ShoppingCartJson.ItemJson.toProduct() = ProductJson(productId = product.productId,
                                                                                        ean13 = product.ean13,
                                                                                        itm8 = product.itm8,
                                                                                        brand = product.brand,
                                                                                        label = product.label,
                                                                                        packaging = product.packaging,
                                                                                        price = product.price,
                                                                                        minAmount = product.minAmount,
                                                                                        maxAmount = product.maxAmount,
                                                                                        weightVolume = product.weightVolume,
                                                                                        pviIncrement = product.pviIncrement,
                                                                                        measureUnit = product.measureUnit,
                                                                                        type = product.type,
                                                                                        unitSalesPriceType = product.unitSalesPriceType,
                                                                                        promotionEndDate = product.promotionEndDate,
                                                                                        imageUrls = product.imageUrl.toList(),
                                                                                        stock = product.stock,
                                                                                        unitRatio = product.unitRatio,
                                                                                        privateData = product.privateData,
                                                                                        stockFlag = product.stockFlag).toProduct()

// Product
fun Product.toJson() = LastSynchronizedShoppingCartJson.ItemJson.ProductJson(
        ean13,
        privateData
)

fun LocalDateTime.toJson() = atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)!!

