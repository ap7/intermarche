package com.intermarche.moninter.data.network.product.details

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson.PictogramJson

data class ProductDetailsJson(@SerializedName("categories") val categories: ProductCategoriesJson, @SerializedName("pictogrammes") val pictograms: List<PictogramJson>)

data class ProductCategoriesJson(@SerializedName("renseignementsPratiques") val usefulInfo: ProductUsefulInfoJson?,
                                 @SerializedName("valeursNutritionnelles") val nutritionFacts: ProductNutritionFactsJson?,
                                 @SerializedName("vitaminesEtSelsMineraux") val vitaminsAndSalts: Map<String, String?>?,
                                 @SerializedName("ingredients") val ingredients: ProductIngredientsJson?,
                                 @SerializedName("origine") val origin: ProductOriginJson?,
                                 @SerializedName("global") val global: ProductGlobalJson?)

data class ProductGlobalJson(@SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double?)


data class ProductUsefulInfoJson(@SerializedName("emballage") val packaging: String?,
                                 @SerializedName("infoAvantages") val advantages: String?)

data class ProductNutritionFactsJson(@SerializedName("valEnergieKcal") val energyKCal: Int?,
                                     @SerializedName("valEnergieKj") val energyKJ: Int?,
                                     @SerializedName("glucidesDontAmidon") val starch: String?,
                                     @SerializedName("glucidesDontSucre") val sugar: String?,
                                     @SerializedName("glucides") val carbohydrates: String?,
                                     @SerializedName("sel") val salt: String?,
                                     @SerializedName("proteines") val protein: String?,
                                     @SerializedName("fibre") val fibers: String?,
                                     @SerializedName("glucidesDontPolyols") val polyols: String?,
                                     @SerializedName("matiereGrasse") val fat: String?)

data class ProductIngredientsJson(@SerializedName("fabricant") val producer: String?,
                                  @SerializedName("infoPratiques") val notice: String?,
                                  @SerializedName("infoLegales") val legal: String?,
                                  @SerializedName("allergene") val allergens: String?,
                                  @SerializedName("infoIngredients") val ingredients: String?)

data class ProductOriginJson(@SerializedName("eleveEn") val raisedAt: String?,
                             @SerializedName("abbatuEn") val killedAt: String?,
                             @SerializedName("variete") val specie: String?,
                             @SerializedName("origine") val origin: String?)