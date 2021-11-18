package com.intermarche.moninter.data.network.product.details

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.CatalogProduct.MKP
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.ProductJson.PictogramJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.data.network.product.ProductMarketPlaceJson
import kotlinx.parcelize.Parcelize

data class ProductDetailsJson(
        @SerializedName("categories") val categories: ProductCategoriesJson?,
        @SerializedName("extension") val extension: ProductDetailsExtensionJson?,
        @SerializedName("idProduit") val productId: String,
        @SerializedName("produitEan13") val ean13: String,
        @SerializedName("marque") val brand: String?,
        @SerializedName("libelle") val label: String?,
        @SerializedName("conditionnement") val packaging: String?,
        @SerializedName("prix") val price: Double,
        @SerializedName("unitPrice") val pricePerUnit: Double?,
        @SerializedName("prixBarre") val strikethroughPrice: Double?,
        @SerializedName("poidsMinimum") val minWeight: Int?,
        @SerializedName("qteMaxPanier") val maxAmount: Int,
        @SerializedName("capacite") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int,
        @SerializedName("typeProduit") val type: ProductTypeJson?,
        @SerializedName("unitePrixVente") val unitSalesPriceType: UnitSalesPriceTypeJson?,
        @SerializedName("images") val imageUrls: List<String>?,
        @SerializedName("stock") val stock: Int,
        @SerializedName("substituable") val isSubstitutable: Boolean,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("avantages") val benefits: List<BenefitJson>?,
        @SerializedName("compatibleConsigne") val isDrive24Compatible: Boolean?,
        @SerializedName("idRayon") val shelveId: Int?,
        @SerializedName("idFamille") val familyId: Int?,
        @SerializedName("pictogrammes") val pictograms: List<PictogramJson>?,
        @SerializedName("collectorPartenaire") val isCollectorPartners: Boolean = false,
        @SerializedName("libelleVignette") val collectorLabel: String? = null,
        @SerializedName("vignetteCollector") val collectorPoint: Int,
        @SerializedName("pictoCollector") val collectorIcon: String? = null,
        @SerializedName("origine") val productOrigin: String? = null,
        @SerializedName("idUnivers") val universeId: Int?,
        @SerializedName("dispoCataloguePdv") val isAvailableInStore: Boolean?,
        @SerializedName("produitsHeterogenes") val productsHeterogeneous: List<ProductJson>? = emptyList(),
        @SerializedName("alternativeProducts", alternate = ["produitsAnnexes"]) val alternativeProductsJson: List<AlternativeProductJson>? = emptyList(),
        @SerializedName("produitsLot") val lotListProductsJson: List<ProductJson>? = emptyList(),
        @SerializedName("marketplace") val marketPlace: ProductMarketPlaceJson?,
        @SerializedName("venteFlash") val FlashSaleJson: FlashSaleJson? = null,
        @SerializedName("francoscore") val francoScore: Int? = null,
        @SerializedName("score") val productScoreInnitDefaultJson: ProductScoreInnitJson? = null,
        @SerializedName("itemId") val itemId: String? = null,
        @SerializedName("itemParentId") val itemParentId: String? = null,
        @SerializedName("customScore") val customProductScoreInnitJson: ProductScoreInnitJson? = null,
        @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null,
        @SerializedName("energyClass") val energyClass: String? = null,
        @SerializedName("repairIndex") val repairIndex: RepairIndexJson? = null)

data class RepairIndexJson(@SerializedName("value") val value: Double?)

data class AlternativeProductJson(@SerializedName("origin") val provider: String?, @SerializedName("product") val productJson: ProductJson)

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


data class ProductCategoriesJson(@SerializedName("global") val global: ProductGlobalJson?,
                                 @SerializedName("renseignementsPratiques") val usefulInfo: ProductUsefulInfoJson?,
                                 @SerializedName("valeursNutritionnelles") val nutritionFacts: ProductNutritionFactsJson?,
                                 @SerializedName("vitaminesEtSelsMineraux") val vitaminsAndSalts: Map<String, String?>?,
                                 @SerializedName("ingredients") val ingredients: ProductIngredientsJson?,
                                 @SerializedName("origine") val origin: ProductOriginJson?)

data class ProductUsefulInfoJson(@SerializedName("emballage") val packaging: String?,
                                 @SerializedName("infoAvantages") val advantages: String?)

data class ProductIngredientsJson(@SerializedName("fabricant") val producer: String?,
                                  @SerializedName("infoPratiques") val notice: String?,
                                  @SerializedName("infoLegales") val legal: String?,
                                  @SerializedName("allergene") val allergens: String?,
                                  @SerializedName("infoIngredients") val ingredients: String?)


data class ProductGlobalJson(@SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double?,
                             @SerializedName("imageMarque") val imageMarque: String?,
                             @SerializedName("libelleEquivalentGrammage") val libelleGrammage: String? = null,
                             @SerializedName("idTypeStockage") val idTypeStockage: String? = null,
                             @SerializedName("poidsUnite") val weightUnit: Int? = null)

data class ProductDetailsExtensionJson(@SerializedName("informations") val informations: ProductInformationsJson?,
                                       @SerializedName("nutrition") val nutrition: ProductNutritionJson?,
                                       @SerializedName("nutriscore") val nutriscore: ProductNutriscoreJson?,
                                       @SerializedName("origine") val origin: List<ProductOriginJson>?,
                                       @SerializedName("features") val features : ProductFeaturesJson?)

data class ProductInformationsJson(@SerializedName("label") val label: String,
                                   @SerializedName("picto") val pictoUrl: String?,
                                   @SerializedName("section") val sections: List<ProductInfoSectionsJson>? = emptyList())

data class ProductFeaturesJson(@SerializedName("section") val sections: List<ProductInfoSectionsJson>?)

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
                                        @SerializedName("groups") val groups: List<ProductNutritionGroupsJson>?)

data class ProductNutritionGroupsJson(@SerializedName("value") val groupValues: List<ProductNutritionSectionsValuesJson>)


data class ProductNutritionSectionsValuesJson(@SerializedName("label") val label: String,
                                              @SerializedName("value") val value: String?,
                                              @SerializedName("rating") val rating: String? = null)

data class ProductOriginJson(@SerializedName("paysElevage") val raisedAt: String? = null,
                             @SerializedName("paysNaissance") val bornAt: String? = null,
                             @SerializedName("paysAbattage") val killedAt: String? = null,
                             @SerializedName("paysTransform") val transformedAt: String? = null,
                             @SerializedName("variete") val variety: String? = null,
                             @SerializedName("espece") val specie: String? = null,
                             @SerializedName("calibre") val calibre: String? = null,
                             @SerializedName("categorie") val category: String? = null,
                             @SerializedName("traitementChimique") val treatment: String? = null,
                             @SerializedName("zonePeche") val fishingZone: String? = null,
                             @SerializedName("sousZonePeche") val fishingSubZone: String? = null,
                             @SerializedName("origine") val origin: String? = null)


@Parcelize
data class ProductScoreInnitJson(@SerializedName("fit") val fit: Float?,
                                 @SerializedName("rating") val scoreInnitRatingJson: ScoreInnitRatingJson?,
                                 @SerializedName("ecoScore") val ecoScore: String?,
                                 @SerializedName("default", alternate = ["innit"]) val default: Float?,
                                 @SerializedName("additives") val additiveJson: List<AdditiveJson>? = emptyList(),
                                 @SerializedName("labels") val labelsJson: ProductInnitLabelsJson? = null,
                                 @SerializedName("qualifications") val qualificationJson: List<ProductInnitQualificationJson>? = emptyList()) : Parcelable

@Parcelize
data class ProductInnitQualificationJson(val key: String?) : Parcelable

@Parcelize
data class ProductInnitKeyValueJson(@SerializedName("key") val key: String?, @SerializedName("display") val label: String?, @SerializedName("type") val type: String?, @SerializedName("displayDetails") val displayDetails: String?) : Parcelable

@Parcelize
data class ProductInnitLabelsJson(@SerializedName("desirable") val desirables: List<ProductInnitKeyValueJson>?, @SerializedName("undesirable") val undesirable: List<ProductInnitKeyValueJson>?, @SerializedName("avoidable") val avoidables: List<ProductInnitKeyValueJson>?, @SerializedName("qualification") val qualification: List<ProductInnitKeyValueJson>?) : Parcelable

@Parcelize
data class AdditiveLevelJson(@SerializedName("key") val key: String?) : Parcelable

@Parcelize
data class AdditiveNameJson(@SerializedName("key") val key: String?, @SerializedName("display") val label: String?, @SerializedName("code") val code: String?) : Parcelable

@Parcelize
data class AdditiveJson(@SerializedName("name") val nameJson: AdditiveNameJson?, @SerializedName("level") val levelJson: AdditiveLevelJson?) : Parcelable

@Parcelize
data class ScoreInnitRatingJson(@SerializedName("key") val key: String?,
                                @SerializedName("display") val display: String?) : Parcelable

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
            itemId = itemId,
            itemParentId = itemParentId,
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
            weightVolume = weightVolume,
            marketPlace = marketPlace,
            catalog = marketPlace?.let { MKP } ?: PDV,
            lotListProductsJson = lotListProductsJson,
            weightUnit = categories?.global?.weightUnit,
            francoScore = francoScore,
            standardProductScoreInnitJson = productScoreInnitDefaultJson,
            customProductScoreInnitJson = customProductScoreInnitJson,
            libelleGrammage = categories?.global?.libelleGrammage)
}
