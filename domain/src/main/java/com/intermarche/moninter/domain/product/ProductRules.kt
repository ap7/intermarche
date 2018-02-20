package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI

val Product.isAvailable: Boolean
    get() = !stockFlag || stock > 0

fun Product.computePrice(quantity: Int): Double {
    if (quantity == 0) return 0.0

    val computedPrice = when (type) {
        PUV, PUP, PPV, PU -> quantity * price
        PVI -> {
            if ((quantity - minQuantity) % quantityInterval != 0) {
                throw IllegalArgumentException("quantity should be $minQuantity + n * $quantityInterval")
            }
            measureUnitCalculated.price * quantity / measureUnitCalculated.ratio
        }

    }
    return Math.round(100.0 * computedPrice) / 100.0
}

val Product.benefit: Benefit?
    get() = benefits.firstOrNull()

val Product.discount: Discount?
    get() = benefits.firstOrNull { it.isDiscount } as Discount?

val Product.price: Double
    get() = discount?.discountedPrice ?: initialPrice
