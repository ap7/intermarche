package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Product(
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
        val stockFlag: Boolean) : Parcelable {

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

    @Parcelize
    data class MeasureUnitCalculated(
            val label: String,
            val ratio: Int,
            val price: Double) : Parcelable

    @Parcelize
    data class CountdownDiscount(val countdown: Int,
                                 val type: String) : Parcelable
}