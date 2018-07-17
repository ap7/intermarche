package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.product.Product

// Product
internal fun ShoppingCartItemDao.ProductWithQuantity.toPair(): Pair<Product, Int> {
    return Product(ean13 = ean13,
                   brand = brand,
                   label = label,
                   conditioning = conditioning,
                   volume = volume,
                   initialPrice = initialPrice,
                   pricePerUnit = pricePerUnit,
                   firstQuantityIncrement = minQuantity,
                   quantityIncrement = quantityInterval,
                   maxQuantityIncrementCount = maxQuantity,
                   stock = stock,
                   type = Product.ProductType.valueOf(type),
                   priceUnitLabel = pricePerUnitLabel,
                   imageUrl = imageUrl,
                   privateData = privateData,
                   isCumbersome = false,
                   benefits = emptyList(),
                   universeId = universeId,
                   shelveId = shelveId,
                   familyId = familyId,
                   pictograms = emptyList(),
                   isAvailableInStore = isAvailableInStore) to shoppingCartQuantity
}

// ShoppingCart.Item
internal fun ShoppingCart.Item.toShoppingCartItemEntity(): ShoppingCartItemEntity {
    return ShoppingCartItemEntity(product.ean13, quantityIncrementCount)
}

// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId, productPrivateData, quantityDiff, date, needsValorization)
}

internal fun ShoppingCartEventEntity.toEvent(): ShoppingCartEventRepository.Event {
    return ShoppingCartEventRepository.Event(productId, productPrivateData, quantityDiff, needsValorization, date)
}
