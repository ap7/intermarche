package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName

data class ProspectusProductListResponseJson(@SerializedName("products") val products: List<ProspectusProductJson>,
                                             @SerializedName("marks") val marks: List<String>,
                                             @SerializedName("universes") val universes: List<ProspectusUniverseJson>)

data class ProspectusProductJson(
        @SerializedName("idProduit") val productId: Long?,
        @SerializedName("libelle") val label: String?,
        @SerializedName("marque") val brand: String?,
        @SerializedName("prix") val price: String?,
        @SerializedName("prixBarre") val oldPrice: String?,
        @SerializedName("idUnivers") val universeId: Int,
        @SerializedName("univers") val universeName: String?,
        @SerializedName("description") val desc1: String?,
        @SerializedName("description2") val desc2: String?,
        @SerializedName("description3") val desc3: String?,
        @SerializedName("origine") val origin: String?,
        @SerializedName("produitEan13") val ean13: String?,
        @SerializedName("conditionnement") val conditioning: String?,
        @SerializedName("avantages") val advantage: ProspectusBenefitJson?,
        @SerializedName("typeProduit") val advantageDetails: ProspectusBenefitDetailsJson?,
        @SerializedName("images") val images: List<ProspectusImageJson>?,
        @SerializedName("page_id") val pageId: Int?,
        @SerializedName("public_id") val publicId: Int?,
        @SerializedName("slug") val slug: String?,
        @SerializedName("mentions") val mentions: String?
)

data class ProspectusBenefitJson(@SerializedName("categorie") val category: String?,
                                 @SerializedName("dateFin") val expirationDate: String?)

data class ProspectusBenefitDetailsJson(
        @SerializedName("code") val type: String?,
        @SerializedName("value") val value: Int?=0,
        @SerializedName("quantiteLot") val bundleQuantity: Int?,
        @SerializedName("remise") val amount: String?
)

data class ProspectusUniverseJson(@SerializedName("id") val id: Int?,
                                  @SerializedName("name") val name: String?)

data class ProspectusImageJson(
        @SerializedName("zoom") val zoom: String?,
        @SerializedName("middle") val middle: String?,
        @SerializedName("thumb") val thumb: String?
)