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
                   collector = toCollector(isCollector, collectorLabel, collectorPoint, collectorIcon)) to shoppingCartQuantity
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
                                                      collector = toCollector(isCollector, collectorLabel, collectorPoint, collectorIcon)),
                                    units = shoppingCartQuantity,
                                    acceptsSubstitution = acceptsSubstitution)
}

// ShoppingCart.Item
internal fun ShoppingCart.Item.toShoppingCartItemEntity(): ShoppingCartItemEntity {
    return ShoppingCartItemEntity(product.ean13, quantityIncrementCount, acceptsSubstitution)
}

/**
 * A constant used to fill quantityDiff with a fictive value
 * for Substitution events
 */
const val CART_SUBSTITUTION_DIFF_VALUE: Int = -99

internal fun ShoppingCartEventRepository.Event.toEventEntity(): ShoppingCartEventEntity {
    return when (this) {
        is ShoppingCartEventRepository.Event.CartEvent -> {
            ShoppingCartEventEntity(productId = productId,
                                    productPrivateData = productPrivateData,
                                    quantityDiff = quantityDiff,
                                    date = date,
                                    needsValorization = needsValorization,
                                    acceptsSubstitution = acceptsSubstitution)
        }
        is ShoppingCartEventRepository.Event.SubstitutionEvent -> {
            ShoppingCartEventEntity(productId = productId,
                                    productPrivateData = productPrivateData,
                                    quantityDiff = CART_SUBSTITUTION_DIFF_VALUE,
                                    date = date,
                                    needsValorization = needsValorization,
                                    acceptsSubstitution = acceptsSubstitution)
        }
    }
}

/*
internal fun ShoppingCartEventEntity.toEvent(): ShoppingCartEventRepository.Event {
    return ShoppingCartEventRepository.Event(productId, productPrivateData, quantityDiff, needsValorization, date)
}
*/

internal fun ShoppingCartEventEntity.toEvent(): ShoppingCartEventRepository.Event {
    return if (quantityDiff == CART_SUBSTITUTION_DIFF_VALUE) {
        ShoppingCartEventRepository.Event.SubstitutionEvent(productId = productId,
                                                            productPrivateData = productPrivateData,
                                                            acceptsSubstitution = acceptsSubstitution,
                                                            needsValorization = needsValorization,
                                                            date = date)
    } else {
        ShoppingCartEventRepository.Event.CartEvent(productId = productId,
                                                    productPrivateData = productPrivateData,
                                                    quantityDiff = quantityDiff,
                                                    acceptsSubstitution = acceptsSubstitution,
                                                    needsValorization = needsValorization,
                                                    date = date)
    }
}

/*
// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.CartEvent.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId = productId,
                                   productPrivateData = productPrivateData,
                                   quantityDiff = quantityDiff,
                                   date = date,
                                   needsValorization = needsValorization)
}


// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.SubstitutionEvent.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId = productId,
                                   productPrivateData = productPrivateData,
                                   acceptsSubstitution = acceptsSubstitution,
                                   date = date,
                                   needsValorization = needsValorization)
}

// ShoppingCartEventRepository.Event
internal fun ShoppingCartEventRepository.Event.toEventEntity(): ShoppingCartEventEntity {
    return ShoppingCartEventEntity(productId, productPrivateData, quantityDiff, date, needsValorization)
    return when(this) {
        is ShoppingCartEventRepository.Event.CartEvent -> ShoppingCartEventEntity(productId = productId,
                                                                                  productPrivateData = productPrivateData,
                                                                                  quantityDiff = quantityDiff,
                                                                                  date = date,
                                                                                  needsValorization = needsValorization)
        is ShoppingCartEventRepository.Event.SubstitutionEvent -> ShoppingCartEventEntity(productId = productId,
                                                                                          productPrivateData = productPrivateData,
                                                                                          acceptsSubstitution = acceptsSubstitution,
                                                                                          date = date,
                                                                                          needsValorization = needsValorization)
        is ShoppingCartEventRepository.Event.CartSubstitutionEvent -> ShoppingCartEventEntity(productId = productId,
                                                                                              productPrivateData = productPrivateData,
                                                                                              quantityDiff = quantityDiff,
                                                                                              date = date,
                                                                                              needsValorization = needsValorization)

    }
}


*/
