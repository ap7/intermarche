package com.intermarche.moninter.data.local.product

import com.intermarche.moninter.domain.product.Product

internal fun Product.toProductEntity() = ProductEntity(ean13 = ean13,
                                                       brand = brand,
                                                       label = label,
                                                       conditioning = conditioning,
                                                       volume = volume,
                                                       initialPrice = initialPrice,
                                                       minQuantity = firstQuantityIncrement,
                                                       quantityInterval = quantityIncrement,
                                                       maxQuantity = maxQuantityIncrementCount,
                                                       stock = stock,
                                                       type = type.name,
                                                       priceUnitLabel = priceUnitLabel,
                                                       unitRatio = unitRatio,
                                                       imageUrl = imageUrl,
                                                       privateData = privateData,
                                                       universeId = universeId)

internal fun ProductEntity.toProduct() = Product(ean13 = ean13,
                                                 brand = brand,
                                                 label = label,
                                                 conditioning = conditioning,
                                                 volume = volume,
                                                 initialPrice = initialPrice,
                                                 firstQuantityIncrement = minQuantity,
                                                 quantityIncrement = quantityInterval,
                                                 maxQuantityIncrementCount = maxQuantity,
                                                 stock = stock,
                                                 type = Product.ProductType.valueOf(type),
                                                 priceUnitLabel = priceUnitLabel,
                                                 unitRatio = unitRatio,
                                                 imageUrl = imageUrl,
                                                 privateData = privateData,
                                                 benefits = listOf(),
                                                 universeId = universeId)


