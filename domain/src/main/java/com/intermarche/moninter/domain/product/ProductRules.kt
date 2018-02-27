package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI

val Product.isAvailable: Boolean
    get() = !stockFlag || stock > 0

fun Product.computePrice(quantity: Int): Double = computePrice(this, this.price, quantity)
fun Product.computeInitialPrice(quantity: Int): Double = computePrice(this, this.initialPrice, quantity)

private fun computePrice(product: Product, price: Double, quantity: Int): Double {
    if (quantity == 0) return 0.0

    val computedPrice = when (product.type) {
        PUV, PUP, PPV, PU -> quantity * price
        PVI -> {
            if ((quantity - product.minQuantity) % product.quantityInterval != 0) {
                throw IllegalArgumentException("quantity should be ${product.minQuantity} + n * ${product.quantityInterval}")
            }
            product.measureUnitCalculated.price * quantity / product.measureUnitCalculated.ratio
        }
    }
    return Math.round(100.0 * computedPrice) / 100.0
}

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
