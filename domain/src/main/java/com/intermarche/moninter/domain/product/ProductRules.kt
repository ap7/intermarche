package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI

val Product.isAvailable: Boolean
    get() = !stockFlag || stock > 0

fun Product.computePrice(quantity: Int): Double = (computeRawPrice(quantity) - computeDiscount(quantity)).round()
fun Product.computeInitialPrice(quantity: Int): Double = if (benefit is BundleDiscount) 0.0 else computeRawPrice(quantity).round()

private fun Product.computeRawPrice(quantityIncrementCount: Int): Double = if (quantityIncrementCount == 0) 0.0 else when (type) {
    PUV, PUP, PPV, PU -> quantityIncrementCount * initialPrice
    PVI -> (pricePerUnit?:0.0) * getQuantity(quantityIncrementCount).toDouble() / 1000.0 //For PVI only we use the price for 1 kg and compute quantity using first increment and pviIncrement
    null -> quantityIncrementCount * initialPrice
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

fun Product.getQuantity(incrementCount: Int) = resolveQuantity(firstQuantityIncrement, quantityIncrement, incrementCount)

fun resolveQuantity(firstQuantityIncrement: Int, quantityIncrement: Int, incrementCount: Int) = if (incrementCount == 0) 0 else firstQuantityIncrement + (quantityIncrement * (incrementCount - 1))
