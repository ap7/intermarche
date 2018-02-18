package com.intermarche.moninter.data.local.product

import com.intermarche.moninter.domain.product.Product

internal fun Product.toProductEntity() = ProductEntity(ean13,
                                                       brand,
                                                       label,
                                                       conditioning,
                                                       volume,
                                                       initialPrice,
                                                       minQuantity,
                                                       maxQuantity,
                                                       quantityInterval,
                                                       stock,
                                                       type.name,
                                                       priceUnitLabel,
                                                       unitRatio,
                                                       imageUrl,
                                                       privateData)

internal fun ProductEntity.toProduct() = Product(ean13,
                                                 brand,
                                                 label,
                                                 conditioning,
                                                 volume,
                                                 initialPrice,
                                                 minQuantity,
                                                 maxQuantity,
                                                 quantityInterval,
                                                 stock,
                                                 Product.ProductType.valueOf(type),
                                                 priceUnitLabel,
                                                 unitRatio,
                                                 imageUrl,
                                                 privateData,
                                                 listOf())


