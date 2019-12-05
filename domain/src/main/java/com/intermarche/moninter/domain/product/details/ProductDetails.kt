package com.intermarche.moninter.domain.product.details

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductMarketPlace
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ProductDetails(val productInfo: ProductInfo?,
                          val nutritionFacts: NutritionFacts?,
                          val informations: ProductInformations?,
                          val nutrition: ProductNutrition?,
                          val nutriscore: ProductNutriscore?,
                          val origin: ProductOrigin?,
                          val product: Product,
                          val ecoparticipationDeee: Double?,
                          val productBrandImage: String?,
                          val productHeterogeneous:List<Product> = emptyList()) : Parcelable

@Parcelize
data class ProductNutriscore(val id: String?,
                             val label: String?,
                             val details: ProductNutriscoreDetails?) : Parcelable

@Parcelize
data class ProductNutriscoreDetails(val referenceUnit: String,
                                    val percentage: Int,
                                    val label: String) : Parcelable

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

@Parcelize
data class ProductInformations(val label: String?,
                               val pictoUrl: String?,
                               val sections: List<ProductInfoSection>?) : Parcelable

@Parcelize
data class ProductInfoSection(val id: ProductInfoSectionIdValues,
                              val type: String,
                              val label: String,
                              val value: String) : Parcelable

@Parcelize
data class ProductNutrition(val label: String?,
                            val pictoUrl: String?,
                            val sections: List<ProductNutritionSection>?) : Parcelable

@Parcelize
data class ProductNutritionSection(val type: String,
                                   val label: String,
                                   val groups: List<List<ProductNutritionSectionValue>>?) : Parcelable

@Parcelize
data class ProductNutritionSectionValue(val label: String,
                                        val value: String) : Parcelable

@Parcelize
data class ProductOrigin(val raisedAt: String?,
                         val killedAt: String?,
                         val specie: String?,
                         val origin: String?) : Parcelable

enum class ProductInfoSectionIdValues {
    INFORMATIONS_PRATIQUES,
    ALLERGENES,
    INFORMATION_FABRICANT,
    INFORMATIONS_INGREDIENTS,
    INFORMATIONS_LEGALES,
    INFORAMTIONS_AVANTAGES,
    INFORAMTIONS_ALCOOL
}


fun ProductInfo.isNull(): Boolean {
    return origin == null &&
            ingredients == null &&
            packaging == null &&
            advantages == null &&
            notice == null &&
            producer == null &&
            legal == null &&
            allergens == null
}