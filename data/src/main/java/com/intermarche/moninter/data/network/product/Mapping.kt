package com.intermarche.moninter.data.network.product

import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.toZonedDateTime


internal fun ProductJson.toProduct() = Product(ean13 = ean13,
                                               brand = brand.nullIfEmpty(),
                                               label = label,
                                               conditioning = packaging,
                                               volume = weightVolume ?: 1,
                                               initialPrice = price,
                                               minQuantity = (minAmount ?: 0).let { if (it == 0) pviIncrement else it },
                                               maxQuantity = maxAmount,
                                               quantityInterval = pviIncrement,
                                               stock = stock,
                                               type = type.toType(),
                                               priceUnitLabel = unitSalesPriceType.value,
                                               unitRatio = (unitRatio ?: 0).let { if (it == 0) 1000 else it },
                                               imageUrl = imageUrls?.first(),
                                               privateData = privateData,
                                               benefits = benefits?.map { it.toBenefit(price) } ?: emptyList())

internal fun ProductJson.ProductTypeJson.toType() = when (code) {
    "PU" -> PU
    "PUP" -> PUP
    "PUV" -> PUV
    "PVI" -> PVI
    "PPV" -> PPV
    else -> throw IllegalArgumentException("Product type code not known $code")
}

internal fun ProductJson.BenefitJson.toBenefit(productPrice: Double) = when (category) {
    BENEFIT_CATEGORY_IMMEDIATE_REDUCTION -> toImmediateReduction(productPrice)
    else -> throw IllegalArgumentException("Benefit type not known $this")
}

private fun ProductJson.BenefitJson.toImmediateReduction(productPrice: Double) = ImmediateReduction(type = type.toType(),
                                                                                                    value = value ?: discount,
                                                                                                    initialPrice = productPrice,
                                                                                                    discount = discount,
                                                                                                    expirationDate = endDate.toZonedDateTime())

private fun String.toType() = when (this) {
    BENEFIT_TYPE_AMOUNT -> ImmediateReduction.Type.AMOUNT
    BENEFIT_TYPE_PERCENTAGE -> ImmediateReduction.Type.PERCENTAGE
    else -> throw IllegalArgumentException("Benefit type not known $this")
}

private const val BENEFIT_CATEGORY_IMMEDIATE_REDUCTION = "RI"
private const val BENEFIT_TYPE_PERCENTAGE = "PCT"
private const val BENEFIT_TYPE_AMOUNT = "DEVISE"

