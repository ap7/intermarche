package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.product.Product

// Product
internal fun ShoppingCartItemDao.ProductWithQuantity.toPair(): Pair<Product, Int> {
    return Product(ean13,
                   brand,
                   label,
                   conditioning,
                   volume,
                   price,
                   priceOrigin,
                   minQuantity,
                   maxQuantity,
                   quantityInterval,
                   stock,
                   Product.ProductType.valueOf(type),
                   measureUnit,
                   Product.MeasureUnitCalculated(measureUnitCalculatedLabel, measureUnitCalculatedRatio, measureUnitCalculatedPrice),
                   countdownDiscount,
                   imageUrl,
                   privateData,
                   stockFlag) to shoppingCartQuantity
}

// ShoppingCart.Item
internal fun ShoppingCart.Item.toShoppingCartItemEntity(): ShoppingCartItemEntity {
    return ShoppingCartItemEntity(product.ean13, units)
}

// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId, productPrivateData, quantityDiff, date)
}

internal fun ShoppingCartEventEntity.toEvent(): ShoppingCartEventRepository.Event {
    return ShoppingCartEventRepository.Event(productId, productPrivateData, quantityDiff, date)
}
