package com.intermarche.moninter.data

import com.intermarche.moninter.data.Product.MeasureUnit
import com.intermarche.moninter.data.Product.ProductType
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.network.product.ProductJson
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
        val minQuantity: Int,
        val maxQuantity: Int,
        val quantityInterval: Int = 1,
        val stock: Int,
        val type: ProductType,
        val measureUnit: MeasureUnit,
        val imageUrl: String?) {

    fun computePrice(quantity: Int): Double {
        if (quantity == 0) return 0.0

        val computedPrice = when (type) {
            PU -> quantity * price
            PUP -> {
                if ((quantity - minQuantity) % quantityInterval != 0) {
                    throw IllegalArgumentException("quantity should be $minQuantity + n * $quantityInterval")
                }
                measureUnit.price * quantity / measureUnit.ratio
            }
        }
        return Math.round(100.0 * computedPrice) / 100.0
    }


    enum class ProductType {
        /**Product sold by piece*/
        PU,
        /**Product sold by weight*/
        PUP
    }

    @Parcel(Parcel.Serialization.BEAN)
    data class MeasureUnit @ParcelConstructor constructor(
            val label: String,
            val ratio: Int,
            val price: Double
    )
}

fun ProductJson.toProduct(): Product {
    val roundedMeasureUnitPrice = Math.round(100.0 * price * unitRatio / (weightVolume ?: minQuantity)) / 100.0
    return Product(ean13 = ean13,
                   brand = brand,
                   label = label,
                   conditioning = conditioning,
                   volume = weightVolume,
                   price = price,
                   minQuantity = minQuantity,
                   maxQuantity = maxQuantity,
                   quantityInterval = pvi,
                   stock = stock,
                   type = ProductType.valueOf(type.code),
                   measureUnit = MeasureUnit(priceType.label, unitRatio, roundedMeasureUnitPrice),
                   imageUrl = imageUrl
    )
}