@file:Suppress("TooManyFunctions")

package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI

val Product.isAvailable: Boolean
    get() = isAvailableInStore ?: false && stock > 0 && price > 0F && maxQuantityIncrementCount > 0

val Product.isFree: Boolean
    get() = price == 0.0

val Product.filterOut: Boolean
    get() = isAvailableInStore ?: false && stock > 0 && isFree

fun Product.computePrice(quantity: Int): Double =
    (computeRawPrice(quantity) - computeDiscount(quantity)).round()

fun Product.computeInitialPrice(quantity: Int, inCart: Boolean = false): Double =
    if (benefit is BundleDiscount) 0.0 else computeRawPrice(quantity, inCart).round()

fun Product.isRecommendable(): Boolean {
    return !this.isMarketPlace
}

@Suppress("NestedBlockDepth")
private fun Product.computeRawPrice(quantityIncrementCount: Int, inCart: Boolean = false): Double =
    if (quantityIncrementCount == 0) {
        0.0
    } else {
        when (type) {
            PUV, PUP, PPV, PU -> quantityIncrementCount * if (inCart) {
                if (isMarketPlace) {
                    marketPlace?.offers?.firstOrNull {
                        it.offerId == this.marketPlace?.offerId
                    }?.prixBarre
                        ?: 0.0
                } else {
                    initialPrice
                }
            } else {
                initialPrice
            }
            PVI -> (
                pricePerUnit
                    ?: 0.0
                ) * getQuantity(quantityIncrementCount).toDouble() / 1000.0 // For PVI only we use the
            // price for 1 kg and compute quantity using first increment and pviIncrement
            null -> quantityIncrementCount * if (inCart) {
                if (isMarketPlace) {
                    marketPlace?.offers?.firstOrNull {
                        it.offerId == this.marketPlace?.offerId
                    }?.prixBarre
                        ?: 0.0
                } else {
                    initialPrice
                }
            } else {
                initialPrice
            }
        }
    }

fun Product.computeDiscount(count: Int) = discount?.computeDiscount(count) ?: 0.0

fun Double.round() = Math.round(100.0 * this) / 100.0

val Product.benefit: Benefit?
    get() {
        return getBenefit(offerId = this.marketPlace?.offerId, product = this)
    }

val Product.benefitList: List<Benefit>
    get() {
        return getBenefitList(this.marketPlace?.offerId, product = this)
    }

fun getBenefitList(offerId: String?, product: Product): List<Benefit> {
    val benefits = if (product.isMarketPlace) {
        product.marketPlace?.benefits ?: run {
            product.marketPlace?.offers?.firstOrNull { it.offerId == offerId }?.benefits
                ?: emptyList()
        }
    } else {
        product.benefits
    }

    return if (benefits.size <= 2) benefits else benefits.subList(0, 2)
}

fun getBenefit(offerId: String?, product: Product): Benefit? {
    return getBenefitList(offerId, product).firstOrNull()
}

fun Item.getBenefit() = getBenefit(offerId = this.offerId, product = product)

val Product.hasBenefit: Boolean
    get() = benefit != null

val Product.discount: Discount?
    get() {
        val benefits = marketPlace?.let {
            val offerId = it.offerId
            it.benefits ?: kotlin.run {
                it.offers?.firstOrNull { similarOffer -> similarOffer.offerId == offerId }?.benefits
            }
        } ?: benefits
        return benefits.firstOrNull { it.isDiscount } as? Discount
    }

val Product.hasDiscount: Boolean
    get() = this.discount != null

val Product.price: Double
    get() = initialPrice - (discount?.unitAmount ?: 0.0)

val Product.hasUnitDiscount: Boolean
    get() = (price != initialPrice) || strikethroughPrice != null

fun Product.getQuantity(incrementCount: Int) =
    resolveQuantity(firstQuantityIncrement, quantityIncrement, incrementCount)

fun resolveQuantity(firstQuantityIncrement: Int, quantityIncrement: Int, incrementCount: Int) =
    if (incrementCount == 0) {
        0
    } else {
        firstQuantityIncrement + (quantityIncrement * (incrementCount - 1))
    }

fun Product.getProductLabelTracking(): List<ProductLabelTracking>? {
    val productLabelTrackingList = mutableListOf<ProductLabelTracking>()
    if (isLocalProducerProduct()) productLabelTrackingList.add(ProductLabelTracking.LOCAL_PRODUCER)
    if (isBio()) productLabelTrackingList.add(ProductLabelTracking.BIO)
    return productLabelTrackingList.toList().takeIf { it.isNotEmpty() }
}

enum class ProductLabelTracking(val trackName: String) {
    BIO("bio"),
    LOCAL_PRODUCER("producteur ici"),
}

fun Product.isLocalProducerProduct(): Boolean {
    return pictograms.any {
        it.idCategory == Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
    }
}

fun Product.isBio(): Boolean {
    return this.getScoreInnit()?.isBio ?: false
}
