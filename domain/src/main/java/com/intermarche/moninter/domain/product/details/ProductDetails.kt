package com.intermarche.moninter.domain.product.details

data class ProductDetails(val informations: ProductInformations?,
                          val nutrition: ProductNutrition?,
                          val nutriscore: ProductNutriscore?,
                          val origin: ProductOrigin?,
                          val ecoparticipationDeee: Double?)

data class ProductNutriscore(val id: String?,
                             val label: String?,
                             val details: ProductNutriscoreDetails?)

data class ProductNutriscoreDetails(val referenceUnit: String,
                                    val percentage: Int,
                                    val label: String)


data class ProductInformations(val label: String?,
                               val pictoUrl: String?,
                               val sections: List<ProductInfoSection>?)

data class ProductInfoSection(val id: ProductInfoSectionIdValues,
                              val type: String,
                              val label: String,
                              val value: String)

data class ProductNutrition(val label: String?,
                            val pictoUrl: String?,
                            val sections: List<ProductNutritionSection>?)

data class ProductNutritionSection(val type: String,
                                   val label: String,
                                   val groups: List<List<ProductNutritionSectionValue>>?)

data class ProductNutritionSectionValue(val label: String,
                                        val value: String)

data class ProductOrigin(val raisedAt: String?,
                         val killedAt: String?,
                         val specie: String?,
                         val origin: String?)

enum class ProductInfoSectionIdValues {
    INFORMATIONS_PRATIQUES,
    ALLERGENES,
    INFORMATION_FABRICANT,
    INFORMATIONS_INGREDIENTS,
    INFORMATIONS_LEGALES,
    INFORAMTIONS_AVANTAGES
}