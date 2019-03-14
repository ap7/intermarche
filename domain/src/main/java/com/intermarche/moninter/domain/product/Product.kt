package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize

// TODO : Normaliser l'appellation "Quantity"
@Parcelize
data class Product(
        val ean13: String,
        val brand: String?,
        val label: String,
        val conditioning: String,
        val volume: Int,
        val initialPrice: Double,
        val pricePerUnit: Double,
        val priceUnitLabel: String,
        val firstQuantityIncrement: Int,
        val quantityIncrement: Int,
        val maxQuantityIncrementCount: Int,
        val stock: Int,
        val isSubstitutable: Boolean = true,
        val type: ProductType,
        val imageUrl: String?,
        val privateData: String?,
        val benefits: List<Benefit>,
        val isCumbersome: Boolean = false,
        val shelveId: Int,
        val familyId: Int,
        val pictograms: List<Pictogram>,
        val productOrigin: String? = null,
        val universeId: Int,
        val isAvailableInStore: Boolean,
        val collector: Collector?) : Parcelable {

    @IgnoredOnParcel
    @Transient
    val stockFlag: Boolean = true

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
    data class CountdownDiscount(val countdown: Int,
                                 val type: String) : Parcelable

    @Parcelize
    data class Pictogram(val id: Int,
                         val idCategory: Int,
                         val labelCategory: String = "",
                         val imageUrl: String = "",
                         val idZone: Int,
                         val tooltip: String = "") : Parcelable {

        enum class CategoryType(val id: Int) {
            QUALITY(6),
            FIFTY_YEARS(29)
        }
    }

    @Parcelize
    data class Collector(val collectorLabel: String, val collectorIcon: String, val collectorPoint: Int) : Parcelable
}
