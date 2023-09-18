package com.intermarche.moninter.data.network.product.details

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.CatalogProduct.MKP
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.CustomBannerJson
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.ProductJson.PictogramJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.data.network.product.ProductMarketPlaceJson

@Keep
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
    @SerializedName("customBanner") val customBanner: CustomBannerJson?,
    @SerializedName("collectorPartenaire") val isCollectorPartners: Boolean = false,
    @SerializedName("libelleVignette") val collectorLabel: String? = null,
    @SerializedName("vignetteCollector") val collectorPoint: Int,
    @SerializedName("pictoCollector") val collectorIcon: String? = null,
    @SerializedName("origine") val productOrigin: String? = null,
    @SerializedName("idUnivers") val universeId: Int?,
    @SerializedName("dispoCataloguePdv") val isAvailableInStore: Boolean?,
    @SerializedName("produitsHeterogenes") val productsHeterogeneous: List<ProductJson>? = emptyList(),
    @SerializedName(
        "alternativeProducts",
        alternate = ["produitsAnnexes"],
    ) val alternativeProductsJson: List<AlternativeProductJson>? = emptyList(),
    @SerializedName("produitsLot") val lotListProductsJson: List<ProductJson>? = emptyList(),
    @SerializedName("marketplace") val marketPlace: ProductMarketPlaceJson?,
    @SerializedName("venteFlash") val flashSaleJson: FlashSaleJson? = null,
    @SerializedName("score") val productScoreInnitDefaultJson: ProductScoreInnitJson? = null,
    @SerializedName("itemId") val itemId: String? = null,
    @SerializedName("itemParentId") val itemParentId: String? = null,
    @SerializedName("customScore") val customProductScoreInnitJson: ProductScoreInnitJson? = null,
    @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null,
    @SerializedName("energyClass") val energyClass: String? = null,
    @SerializedName("repairIndex") val repairIndex: RepairIndexJson? = null,
    @SerializedName("retailerBrand") val retailerBrandJson: RetailerBrandJson? = null,
    @SerializedName("everydayProductAtBestPrice") val isEverydayProductAtBestPrice: Boolean? = null,
    @SerializedName("sponsoredShop") val sponsoredShop: SponsoredShopJson? = null,

)

@Keep
data class RetailerBrandJson(@SerializedName("shopId") val shopId: String? = null)

@Keep
data class RepairIndexJson(@SerializedName("value") val value: Double?)

@Keep
data class AlternativeProductJson(
    @SerializedName("origin") val provider: String?,
    @SerializedName("product") val productJson: ProductJson,
)

@Keep
data class ProductNutritionFactsJson(
    @SerializedName("valEnergieKcal") val energyKCal: Double?,
    @SerializedName("valEnergieKj") val energyKJ: Double?,
    @SerializedName("glucidesDontAmidon") val starch: String?,
    @SerializedName("glucidesDontSucre") val sugar: String?,
    @SerializedName("glucides") val carbohydrates: String?,
    @SerializedName("sel") val salt: String?,
    @SerializedName("proteines") val protein: String?,
    @SerializedName("fibre") val fibers: String?,
    @SerializedName("glucidesDontPolyols") val polyols: String?,
    @SerializedName("matiereGrasse") val fat: String?,
)

@Keep
data class ProductCategoriesJson(
    @SerializedName("global") val global: ProductGlobalJson?,
    @SerializedName("renseignementsPratiques") val usefulInfo: ProductUsefulInfoJson?,
    @SerializedName("valeursNutritionnelles") val nutritionFacts: ProductNutritionFactsJson?,
    @SerializedName("vitaminesEtSelsMineraux") val vitaminsAndSalts: Map<String, String?>?,
    @SerializedName("ingredients") val ingredients: ProductIngredientsJson?,
    @SerializedName("origine") val origin: Map<String, String?>? = null,
)

@Keep
data class ProductUsefulInfoJson(
    @SerializedName("emballage") val packaging: String?,
    @SerializedName("infoAvantages") val advantages: String?,
)

@Keep
data class ProductIngredientsJson(
    @SerializedName("fabricant") val producer: String?,
    @SerializedName("infoPratiques") val notice: String?,
    @SerializedName("infoLegales") val legal: String?,
    @SerializedName("allergene") val allergens: String?,
    @SerializedName("infoIngredients") val ingredients: String?,
)

@Keep
data class ProductGlobalJson(
    @SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Double?,
    @SerializedName("imageMarque") val imageMarque: String?,
    @SerializedName("libelleEquivalentGrammage") val libelleGrammage: String? = null,
    @SerializedName("idTypeStockage") val idTypeStockage: String? = null,
    @SerializedName("poidsUnite") val weightUnit: Int? = null,
)

@Keep
data class ProductDetailsExtensionJson(
    @SerializedName("informations") val informations: ProductInformationsJson?,
    @SerializedName("nutrition") val nutrition: ProductNutritionJson?,
    @SerializedName("nutriscore") val nutriscore: ProductNutriscoreJson?,
    @SerializedName("features") val features: ProductFeaturesJson?,
)

@Keep
data class ProductInformationsJson(
    @SerializedName("label") val label: String,
    @SerializedName("picto") val pictoUrl: String?,
    @SerializedName("section") val sections: List<ProductInfoSectionsJson>? = emptyList(),
)

@Keep
data class ProductFeaturesJson(
    @SerializedName("section") val sections: List<ProductInfoSectionsJson>?,
)

@Keep
data class ProductInfoSectionsJson(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("label") val label: String,
    @SerializedName("value") val value: String,
)

@Keep
data class ProductNutritionJson(
    @SerializedName("label") val label: String,
    @SerializedName("picto") val pictoUrl: String?,
    @SerializedName("section") val sections: List<ProductNutritionSectionsJson>?,
)

@Keep
data class ProductNutriscoreJson(
    @SerializedName("id") val id: String,
    @SerializedName("label") val label: String,
    @SerializedName("detail") val details: ProductNutriscoreDetailsJson?,
)

@Keep
data class ProductNutriscoreDetailsJson(
    @SerializedName("referenceUnit") val referenceUnit: String,
    @SerializedName("percentage") val percentage: Int,
    @SerializedName("label") val label: String,
)

@Keep
data class ProductNutritionSectionsJson(
    @SerializedName("type") val type: String,
    @SerializedName("label") val label: String,
    @SerializedName("groups") val groups: List<ProductNutritionGroupsJson>?,
)

@Keep
data class ProductNutritionGroupsJson(
    @SerializedName("value") val groupValues: List<ProductNutritionSectionsValuesJson>,
)

@Keep
data class ProductNutritionSectionsValuesJson(
    @SerializedName("label") val label: String,
    @SerializedName("value") val value: String?,
    @SerializedName("rating") val rating: String? = null,
)

@Keep
data class ProductScoreInnitJson(
    @SerializedName("fit") val fit: Float?,
    @SerializedName("rating") val scoreInnitRatingJson: ScoreInnitRatingJson?,
    @SerializedName("ecoScore") val ecoScore: String?,
    @SerializedName("default", alternate = ["innit"]) val default: Float?,
    @SerializedName("additives") val additiveJson: List<AdditiveJson>? = emptyList(),
    @SerializedName("labels") val labelsJson: ProductInnitLabelsJson? = null,
    @SerializedName("qualifications") val qualificationJson: List<ProductInnitQualificationJson>? = emptyList(),
)

@Keep
data class ProductInnitQualificationJson(val key: String?)

@Keep
data class ProductInnitKeyValueJson(
    @SerializedName("key") val key: String?,
    @SerializedName("display") val label: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("displayDetails") val displayDetails: String?,
)

@Keep
data class ProductInnitLabelsJson(
    @SerializedName("desirable") val desirables: List<ProductInnitKeyValueJson>?,
    @SerializedName("undesirable") val undesirable: List<ProductInnitKeyValueJson>?,
    @SerializedName("avoidable") val avoidables: List<ProductInnitKeyValueJson>?,
    @SerializedName("qualification") val qualification: List<ProductInnitKeyValueJson>?,
)

@Keep
data class AdditiveLevelJson(@SerializedName("key") val key: String?)

@Keep
data class AdditiveNameJson(
    @SerializedName("key") val key: String?,
    @SerializedName("display") val label: String?,
    @SerializedName("code") val code: String?,
)

@Keep
data class AdditiveJson(
    @SerializedName("name") val nameJson: AdditiveNameJson?,
    @SerializedName("level") val levelJson: AdditiveLevelJson?,
)

@Keep
data class ScoreInnitRatingJson(
    @SerializedName("key") val key: String?,
    @SerializedName("display") val display: String?,
)

@Keep
data class SponsoredShopJson(
    @SerializedName("label") val label: String?,
    @SerializedName("shopId") val shopId: String?,
)

internal fun ProductDetailsJson.toProductJson(): ProductJson {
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
        customBanner = customBanner,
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
        standardProductScoreInnitJson = productScoreInnitDefaultJson,
        customProductScoreInnitJson = customProductScoreInnitJson,
        libelleGrammage = categories?.global?.libelleGrammage,
        isEverydayProductAtBestPrice = isEverydayProductAtBestPrice ?: false,
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
    )
}
