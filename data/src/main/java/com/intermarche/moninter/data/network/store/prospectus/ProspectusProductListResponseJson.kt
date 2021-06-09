package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.AddToCartRulesJson
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson

data class ProspectusProductListResponseJson(@SerializedName("products") val products: List<ProspectusProductJson>,
                                             @SerializedName("marks", alternate = ["brands"]) val marks: List<String>,
                                             @SerializedName("universes") val universes: List<ProspectusUniverseJson>)


data class ProspectusProductJson(
        @SerializedName("idProduit") val productId: Long? = null,
        @SerializedName("itemId") val itemId: Int? = null,
        @SerializedName("itemParentId") val itemParentId: String? = null,
        @SerializedName("productEAN", alternate = ["produitEan13"]) val ean13: String?,
        @SerializedName("brand", alternate = ["marque"]) val brand: String?,
        @SerializedName("label", alternate = ["libelle"]) val label: String?,
        @SerializedName("packaging", alternate = ["conditionnement"]) val packaging: String?,
        @SerializedName("price") val price: Double?,
        @SerializedName("prix") val priceLegacy: String?,
        @SerializedName("strikethroughPrice") val strikethroughPrice: Double?,
        @SerializedName("prixBarre") val strikethroughPriceLegacy: String?,
        @SerializedName("minimumWeight") val minWeight: Int? = null,
        @SerializedName("maxCartQuantity") val maxAmount: Int? = null,
        @SerializedName("weightIncrement") val pviIncrement: Int? = null,
        @SerializedName("productType") val type: ProductTypeJson? = null,
        @SerializedName("sellingPriceUnit") val unitSalesPriceType: UnitSalesPriceTypeJson? = null,
        @SerializedName("images") val images: List<ProspectusImageJson>? = emptyList(),
        @SerializedName("stock") val stock: Int? = null,
        @SerializedName("promotions") val benefits: List<BenefitJson>? = emptyList(),
        @SerializedName("pictograms") val pictograms: List<ProspectusImageJson>? = emptyList(),
        @SerializedName("origine") val productOrigin: String? = null,
        @SerializedName("universeId", alternate = ["idUnivers"]) val universeId: Int? = null,
        @SerializedName("universe", alternate = ["univers"]) val universe: String? = null,
        @SerializedName("description") val description: String? = null,
        @SerializedName("description2") val description2: String? = null,
        @SerializedName("description3") val description3: String? = null,
        @SerializedName("origin") val origin: String?,
        @SerializedName("cacomId") val cacomId: Long? = null,
        @SerializedName("pageId") val prosperctusPageId: Long?,
        @SerializedName("publicId") val publicId: Long?,
        @SerializedName("slug") val slug: String?,
        @SerializedName("mentions") val mentions: String? = null,
        @SerializedName("itmExclusivity") val itmExclusivity: Boolean? = null,
        @SerializedName("licence") val licence: String? = null,
        @SerializedName("greenTax") val greenTax: String? = null,
        @SerializedName("onlineInfoLink") val onlineInfoLink: String? = null,
        @SerializedName("youtubeVideoLink") val youtubeVideoLink: String? = null,
        @SerializedName("legalNotice") val legalNotice: String? = null,
        @SerializedName("addToCartRules") val addToCartRules: AddToCartRulesJson? = null,
        @SerializedName("metadata") val metadata: MetaDataProductJson? = null,
        @SerializedName("unitPrice") val unitPrice: Double? = null
)


data class ProspectusUniverseJson(@SerializedName("id") val id: Int?,
                                  @SerializedName("name") val name: String?)

data class ProspectusImageJson(
        @SerializedName("zoom") val zoom: String?,
        @SerializedName("middle") val middle: String?,
        @SerializedName("thumb") val thumb: String?
)

data class MetaDataProductJson(@SerializedName("technicalId") val technicalId: Long?)