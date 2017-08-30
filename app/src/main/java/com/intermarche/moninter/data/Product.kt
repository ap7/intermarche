package com.intermarche.moninter.data

import com.intermarche.moninter.data.Product.Info
import com.intermarche.moninter.data.Product.Label
import com.intermarche.moninter.data.Product.MeasureUnitCalculated
import com.intermarche.moninter.data.Product.ProductType
import com.intermarche.moninter.data.Product.ProductType.PPV
import com.intermarche.moninter.data.Product.ProductType.PU
import com.intermarche.moninter.data.Product.ProductType.PUP
import com.intermarche.moninter.data.Product.ProductType.PUV
import com.intermarche.moninter.data.Product.ProductType.PVI
import com.intermarche.moninter.network.product.ProductJson
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import java.text.SimpleDateFormat
import java.util.Locale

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

fun ProductJson.toProduct(): Product {
    val type = ProductType.valueOf(type.code)
    val roundedMeasureUnitPrice: Double
    roundedMeasureUnitPrice = when (type) {
        PU -> Math.round(100.0 * price) / 100.0
        PVI, PUP, PUV, PPV -> Math.round(100.0 * (price * if (unitRatio == 0) 1000 else unitRatio) / weightVolume!!) / 100.0
    }
    val dateFormat = SimpleDateFormat("YYYY-MM-dd", Locale.FRENCH)
    return Product(ean13 = ean13,
                   brand = brand,
                   label = label,
                   conditioning = packaging,
                   volume = weightVolume,
                   price = price,
                   priceOrigin = priceOrigin,
                   minQuantity = if (minAmount == 0) pviIncrement else minAmount,
                   maxQuantity = maxAmount,
                   quantityInterval = pviIncrement,
                   stock = stock,
                   type = type,
                   measureUnit = measureUnit ?: when (type) {
                       PU -> null
                       PVI, PUP, PPV -> "g"
                       PUV -> "ml"
                   },
                   measureUnitCalculated = MeasureUnitCalculated(unitSalesPriceType.value, if (unitRatio == 0) 1000 else unitRatio, roundedMeasureUnitPrice),
                   labels = labels?.map { it.toLabel() },
                   infos = infos?.map { it.toInfo() },
                   countdownDiscount = if (promotionEndDate != null) dateFormat.parse(promotionEndDate).time else null,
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