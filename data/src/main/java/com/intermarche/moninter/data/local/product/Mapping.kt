package com.intermarche.moninter.data.local.product

import com.intermarche.moninter.domain.product.Product

internal fun Product.toProductEntity() = ProductEntity(ean13,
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
                                                       type.name,
                                                       measureUnit,
                                                       measureUnitCalculated.label,
                                                       measureUnitCalculated.ratio,
                                                       measureUnitCalculated.price,
                                                       countdownDiscount,
                                                       imageUrl,
                                                       privateData,
                                                       stockFlag)

internal fun ProductEntity.toProduct() = Product(ean13,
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
                                                 Product.MeasureUnitCalculated(measureUnitCalculatedLabel,
                                                                               measureUnitCalculatedRatio,
                                                                               measureUnitCalculatedPrice),
                                                 countdownDiscount,
                                                 imageUrl,
                                                 privateData,
                                                 stockFlag
)


