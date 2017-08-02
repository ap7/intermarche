package com.intermarche.moninter.data

import com.intermarche.moninter.data.Product.CountdownDiscount
import com.intermarche.moninter.data.Product.Info
import com.intermarche.moninter.data.Product.Label
import com.intermarche.moninter.data.Product.MeasureUnit
import com.intermarche.moninter.data.Product.MeasureUnitCalculated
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
        val priceOrigin: Double? = null,
        val minQuantity: Int,
        val maxQuantity: Int,
        val quantityInterval: Int = 1,
        val stock: Int,
        val type: ProductType,
        val measureUnit: MeasureUnit,
        val measureUnitCalculated: MeasureUnitCalculated,
        val labels: List<Label>? = null,
        val infos: List<Info>? = null,
        val countdownDiscount: CountdownDiscount? = null,
        val imageUrl: String?) {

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
            PU -> quantity * price
            PUP -> {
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
        /**Product sold by weight*/
        PUP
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

fun ProductJson.toProduct(): Product {
    val roundedMeasureUnitPrice = Math.round(100.0 * price * unitRatio / (weightVolume ?: minQuantity)) / 100.0
    return Product(ean13 = ean13,
                   brand = brand,
                   label = label,
                   conditioning = conditioning,
                   volume = weightVolume,
                   price = price,
                   priceOrigin = priceOrigin,
                   minQuantity = minQuantity,
                   maxQuantity = maxQuantity,
                   quantityInterval = pvi,
                   stock = stock,
                   type = ProductType.valueOf(type.code),
                   measureUnit = MeasureUnit(measureUnit.code, measureUnit.label),
                   measureUnitCalculated = MeasureUnitCalculated(priceType.label, unitRatio, roundedMeasureUnitPrice),
                   labels = labels?.map { it.toLabel() },
                   infos = infos?.map { it.toInfo() },
                   countdownDiscount = countdownDiscount?.toCountdownDiscount(),
                   imageUrl = imageUrl
    )
}

fun ProductJson.Label.toLabel(): Label {
    return Label(id = id,
                 label = label)
}

fun ProductJson.Info.toInfo(): Info {
    return Info(id = id,
                picture = picture)

}

fun ProductJson.CountdownDiscount.toCountdownDiscount(): CountdownDiscount {
    return CountdownDiscount(countdown = countdown,
                             type = type)
}