package com.intermarche.moninter.data.local.product

import com.intermarche.moninter.domain.product.Product

internal fun Product.toProductEntity() = ProductEntity(ean13 = ean13,
                                                       brand = brand,
                                                       label = label,
                                                       conditioning = conditioning,
                                                       volume = volume,
                                                       initialPrice = initialPrice,
                                                       pricePerUnit = pricePerUnit,
                                                       minQuantity = firstQuantityIncrement,
                                                       quantityInterval = quantityIncrement,
                                                       maxQuantity = maxQuantityIncrementCount,
                                                       stock = stock,
                                                       type = type.name,
                                                       pricePerUnitLabel = priceUnitLabel,
                                                       imageUrl = imageUrl,
                                                       privateData = privateData,
                                                       isCumbersome = isCumbersome,
                                                       universeId = universeId,
                                                       shelveId = shelveId,
                                                       familyId = familyId,
                                                       isAvailableInStore = isAvailableInStore)

internal fun ProductEntity.toProduct() = Product(ean13 = ean13,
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
                                                 isCumbersome = isCumbersome,
                                                 benefits = listOf(),
                                                 universeId = universeId,
                                                 shelveId = shelveId,
                                                 familyId = familyId,
                                                 pictograms = emptyList(),
                                                 isAvailableInStore = isAvailableInStore)


