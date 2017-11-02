package com.intermarche.moninter.domain.product

import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import org.parceler.Parcel
import org.parceler.ParcelConstructor

@Parcel(Parcel.Serialization.BEAN)
data class Product @ParcelConstructor constructor(
        val ean13: String,
        val brand: String?,
        val label: String,
        val conditioning: String,
        val volume: Int?,
        val price: Double,
        val priceOrigin: Double? = null,
        val minQuantity: Int,
        val maxQuantity: Int,
        val quantityInterval: Int = 1,
        val stock: Int?,
        val type: ProductType,
        val measureUnit: String?,
        val measureUnitCalculated: MeasureUnitCalculated,
        val labels: List<Label>? = null,
        val infos: List<Info>? = null,
        val countdownDiscount: Long? = null,
        val imageUrl: String?,
        val privateData: String? = null,
        val stockFlag: Boolean) {

    @Parcel(Parcel.Serialization.BEAN)
    data class Label @ParcelConstructor constructor(val id: String,
                                                    val label: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class Info @ParcelConstructor constructor(val id: String,
                                                   val picture: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class CountdownDiscount @ParcelConstructor constructor(val countdown: Int,
                                                                val type: String)

    fun computePrice(quantity: Int): Double {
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


    enum class ProductType {
        /**Product sold by piece*/
        PU,
        /**Product sold by piece / weight*/
        PUP,
        /**Product sold by piece / volume*/
        PUV,
        /**Product sold by weight interval*/
        PVI,
        /**Product sold by piece / variable weight*/
        PPV
    }

    @Parcel(Parcel.Serialization.BEAN)
    data class MeasureUnitCalculated @ParcelConstructor constructor(
            val label: String,
            val ratio: Int,
            val price: Double
    )

    @Parcel(Parcel.Serialization.BEAN)
    data class MeasureUnit @ParcelConstructor constructor(
            val code: String,
            val label: String
    )
}