package com.intermarche.moninter.data.network.product.details

import com.google.gson.annotations.SerializedName

data class ProductDetailsJson(@SerializedName("categories") val categories: ProductCategoriesJson?,
                              @SerializedName("extension") val extension: ProductDetailsExtensionJson?)

data class ProductCategoriesJson(@SerializedName("global") val global: ProductGlobalJson?)

data class ProductGlobalJson(@SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double?)

data class ProductDetailsExtensionJson(@SerializedName("informations") val informations: ProductInformationsJson?,
                                       @SerializedName("nutrition") val nutrition: ProductNutritionJson?,
                                       @SerializedName("nutriscore") val nutriscore: ProductNutriscoreJson?,
                                       @SerializedName("origine") val origin: List<ProductOriginJson>?)

data class ProductInformationsJson(@SerializedName("label") val label: String,
                                   @SerializedName("picto") val pictoUrl: String?,
                                   @SerializedName("section") val sections: List<ProductInfoSectionsJson>?)

data class ProductInfoSectionsJson(@SerializedName("id") val id: String,
                                   @SerializedName("type") val type: String,
                                   @SerializedName("label") val label: String,
                                   @SerializedName("value") val value: String)

data class ProductNutritionJson(@SerializedName("label") val label: String,
                                @SerializedName("picto") val pictoUrl: String?,
                                @SerializedName("section") val sections: List<ProductNutritionSectionsJson>?)

data class ProductNutriscoreJson(@SerializedName("id") val id: String,
                                 @SerializedName("label") val label: String,
                                 @SerializedName("detail") val details: ProductNutriscoreDetailsJson?)

data class ProductNutriscoreDetailsJson(@SerializedName("referenceUnit") val referenceUnit: String,
                                        @SerializedName("percentage") val percentage: Int,
                                        @SerializedName("label") val label: String)

data class ProductNutritionSectionsJson(@SerializedName("type") val type: String,
                                        @SerializedName("label") val label: String,
                                        @SerializedName("groups") val groups: Map<String, List<ProductNutritionSectionsValuesJson>>?)


data class ProductNutritionSectionsValuesJson(@SerializedName("label") val label: String,
                                              @SerializedName("value") val value: String)

data class ProductOriginJson(@SerializedName("eleveEn") val raisedAt: String?,
                             @SerializedName("abattuEn") val killedAt: String?,
                             @SerializedName("variete") val specie: String?,
                             @SerializedName("origine") val origin: String?)
