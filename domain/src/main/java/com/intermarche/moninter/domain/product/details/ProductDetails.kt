package com.intermarche.moninter.domain.product.details

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ProductDetails(val productInfo: ProductInfo?,
                          val product: Product? = null,
                          val nutritionFacts: NutritionFacts?, val pictograms: List<Pictogram>? = emptyList()) : Parcelable

@Parcelize
data class ProductInfo(val ingredients: String?,
                       val origin: ProductOrigin?,
                       val packaging: String?,
                       val advantages: String?,
                       val notice: String?,
                       val producer: String?,
                       val legal: String?,
                       val allergens: List<String>?) : Parcelable

@Parcelize
data class ProductOrigin(val raisedAt: String?, val killedAt: String?, val specie: String?, val origin: String?) : Parcelable

@Parcelize
data class NutritionFacts(val energyKCal: Int?,
                          val energyKJ: Int?,
                          val starch: String?,
                          val sugar: String?,
                          val carbohydrates: String?,
                          val salt: String?,
                          val protein: String?,
                          val fibers: String?,
                          val polyols: String?,
                          val fat: String?) : Parcelable