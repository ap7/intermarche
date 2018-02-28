package com.intermarche.moninter.domain.product

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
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
        val minQuantity: Int, // = valeur de l'incrément initial -> ex. 300g
        val maxQuantity: Int,  // = nbre max d'articles dans le panier -> ex. 99
        val quantityInterval: Int = 1, // = valeur de l'incrément -> ex. 150g
        val stock: Int,
        val type: ProductType,
        val priceUnitLabel: String,
        val unitRatio: Int,
        val imageUrl: String?,
        val privateData: String?,
        val benefits: List<Benefit>) : Parcelable {

    @Transient
    val measureUnitCalculated: MeasureUnitCalculated = {
        val roundedMeasureUnitPrice = when (type) {
            PU -> Math.round(100.0 * price) / 100.0
            PVI, PUP, PUV, PPV -> Math.round(100.0 * (price * unitRatio / volume)) / 100.0
        }
        MeasureUnitCalculated(priceUnitLabel, unitRatio, roundedMeasureUnitPrice)
    }.invoke()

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
    data class MeasureUnitCalculated(
            val label: String,
            val ratio: Int,
            val price: Double) : Parcelable

    @Parcelize
    data class CountdownDiscount(val countdown: Int,
                                 val type: String) : Parcelable
}