package com.intermarche.moninter.data.local.cart

import com.intermarche.moninter.data.network.product.toCollector
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository
import com.intermarche.moninter.domain.product.Product

// Product
//TODO delete after migrating tests to [ShoppingCartItemDao.ProductWithQuantity::toCartItem]
@Deprecated("Substitution introduced the need of more than a Pair, so instead we create the cart Item",
            ReplaceWith("ShoppingCartItemDao.ProductWithQuantity::toCartItem"))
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
                   isSubstitutable = isSubstitutable,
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
                   isAvailableInStore = isAvailableInStore,
                   collector = isCollector.let { toCollector(isCollector, collectorLabel, collectorPoint, collectorIcon) }) to shoppingCartQuantity
}

//TODO test
internal fun ShoppingCartItemDao.ProductWithQuantity.toCartItem(): ShoppingCart.Item {
    return ShoppingCart.Item.create(product = Product(ean13 = ean13,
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
                                                      isSubstitutable = isSubstitutable,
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
                                                      isAvailableInStore = isAvailableInStore,
                                                      collector = isCollector.let { toCollector(isCollector, collectorLabel, collectorPoint, collectorIcon)}),
                                    units = shoppingCartQuantity,
                                    acceptsSubstitution = acceptsSubstitution)
}

// ShoppingCart.Item
internal fun ShoppingCart.Item.toShoppingCartItemEntity(): ShoppingCartItemEntity {
    return ShoppingCartItemEntity(product.ean13, quantityIncrementCount, product.isSubstitutable)
    //TODO handle substitution
}

// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId = productId,
                                   productPrivateData = productPrivateData,
                                   quantityDiff = quantityDiff,
                                   date = date,
                                   needsValorization = needsValorization,
                                   acceptsSubstitution = false)
    //TODO handle substitution
}

internal fun ShoppingCartEventEntity.toEvent(): ShoppingCartEventRepository.Event {
    return ShoppingCartEventRepository.Event(productId, productPrivateData, quantityDiff, needsValorization, date)
    //TODO handle substitution
}
