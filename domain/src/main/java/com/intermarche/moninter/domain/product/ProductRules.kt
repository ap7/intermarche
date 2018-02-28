package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI

val Product.isAvailable: Boolean
    get() = !stockFlag || stock > 0

fun Product.computePrice(quantity: Int): Double = (computeRawPrice(quantity) - computeDiscount(quantity)).round()
fun Product.computeInitialPrice(quantity: Int): Double = computeRawPrice(quantity).round()

private fun Product.computeRawPrice(quantity: Int): Double = if (quantity == 0) 0.0 else when (type) {
    PUV, PUP, PPV, PU -> quantity * initialPrice
    PVI -> {
        if ((quantity - minQuantity) % quantityInterval != 0) {
            throw IllegalArgumentException("quantity should be ${minQuantity} + n * ${quantityInterval}")
        }
        measureUnitCalculated.price * quantity / measureUnitCalculated.ratio
    }
}

fun Product.computeDiscount(count: Int) = discount?.computeDiscount(count) ?: 0.0

fun Double.round() = Math.round(100.0 * this) / 100.0

val Product.benefit: Benefit?
    get() = benefits.firstOrNull()

val Product.hasBenefit: Boolean
    get() = benefit != null

val Product.discount: Discount?
    get() = benefits.firstOrNull { it.isDiscount } as Discount?

val Product.hasDiscount: Boolean
    get() = this.discount != null

val Product.price: Double
    get() = initialPrice - (discount?.unitAmount ?: 0.0)

val Product.hasUnitDiscount: Boolean
    get() = price != initialPrice
