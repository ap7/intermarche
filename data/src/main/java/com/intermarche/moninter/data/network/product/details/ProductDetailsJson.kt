package com.intermarche.moninter.data.network.product.details

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.ProductJson.PictogramJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson

data class ProductDetailsJson(
        @SerializedName("idProduit") val productId: String?,
        @SerializedName("produitEan13") val ean13: String,
        @SerializedName("marque") val brand: String?,
        @SerializedName("libelle") val label: String,
        @SerializedName("conditionnement") val packaging: String,
        @SerializedName("prix") val price: Double,
        @SerializedName("prixKg") val pricePerUnit: Double,
        @SerializedName("prixBarre") val strikethroughPrice: Double?,
        @SerializedName("poidsMinimum") val minWeight: Int?,
        @SerializedName("qteMaxPanier") val maxAmount: Int,
        @SerializedName("capacite") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int,
        @SerializedName("typeProduit") val type: ProductTypeJson,
        @SerializedName("unitePrixVente") val unitSalesPriceType: UnitSalesPriceTypeJson,
        @SerializedName("images") val imageUrls: List<String>?,
        @SerializedName("stock") val stock: Int,
        @SerializedName("substituable") val isSubstitutable: Boolean,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("avantages") val benefits: List<BenefitJson>?,
        @SerializedName("compatibleConsigne") val isDrive24Compatible: Boolean?,
        @SerializedName("idRayon") val shelveId: Int,
        @SerializedName("idFamille") val familyId: Int,
        @SerializedName("pictogrammes") val pictograms: List<PictogramJson>?,
        @SerializedName("collectorPartenaire") val isCollectorPartners: Boolean,
        @SerializedName("libelleVignette") val collectorLabel: String? = null,
        @SerializedName("vignetteCollector") val collectorPoint: Int,
        @SerializedName("pictoCollector") val collectorIcon: String? = null,
        @SerializedName("origine") val productOrigin: String? = null,
        @SerializedName("idUnivers") val universeId: Int,
        @SerializedName("dispoCataloguePdv") val isAvailableInStore: Boolean,
        @SerializedName("categories") val categories: ProductCategoriesJson
)

data class ProductCategoriesJson(@SerializedName("renseignementsPratiques") val usefulInfo: ProductUsefulInfoJson?,
                                 @SerializedName("valeursNutritionnelles") val nutritionFacts: ProductNutritionFactsJson?,
                                 @SerializedName("vitaminesEtSelsMineraux") val vitaminsAndSalts: Map<String, String?>?,
                                 @SerializedName("ingredients") val ingredients: ProductIngredientsJson?,
                                 @SerializedName("origine") val origin: ProductOriginJson?)


data class ProductUsefulInfoJson(@SerializedName("emballage") val packaging: String?,
                                 @SerializedName("infoAvantages") val advantages: String?)

data class ProductNutritionFactsJson(@SerializedName("valEnergieKcal") val energyKCal: Double?,
                                     @SerializedName("valEnergieKj") val energyKJ: Double?,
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

fun ProductDetailsJson.toProductJson(): ProductJson {
    return ProductJson(
            productId = productId,
            type = type,
            productOrigin = productOrigin,
            collectorLabel = collectorLabel,
            collectorIcon = collectorIcon,
            pricePerUnit = pricePerUnit,
            label = label,
            stock = stock,
            brand = brand,
            ean13 = ean13,
            price = price,
            pviIncrement = pviIncrement,
            benefits = benefits,
            collectorPoint = collectorPoint,
            familyId = familyId,
            imageUrls = imageUrls,
            isAvailableInStore = isAvailableInStore,
            isCollectorPartners = isCollectorPartners,
            isDrive24Compatible = isDrive24Compatible,
            isSubstitutable = isSubstitutable,
            maxAmount = maxAmount,
            minWeight = minWeight,
            packaging = packaging,
            pictograms = pictograms,
            privateData = privateData,
            shelveId = shelveId,
            strikethroughPrice = strikethroughPrice,
            unitSalesPriceType = unitSalesPriceType,
            universeId = universeId,
            weightVolume = weightVolume
    )
}