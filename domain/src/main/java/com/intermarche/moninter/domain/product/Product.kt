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
        val countdownDiscount: Long? = null,
        val imageUrl: String?,
        val privateData: String? = null,
        val stockFlag: Boolean) {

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
    data class CountdownDiscount @ParcelConstructor constructor(val countdown: Int,
                                                                val type: String)
}