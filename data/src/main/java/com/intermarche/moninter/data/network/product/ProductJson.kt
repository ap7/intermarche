package com.intermarche.moninter.data.network.product

import com.google.gson.annotations.SerializedName

data class ProductJson(
        @SerializedName("idProduit") val productId: String?,
        @SerializedName("produitEan13") val ean13: String,
        @SerializedName("productItm8") val itm8: String?,  // Obsolete ?
        @SerializedName("marque") val brand: String?,
        @SerializedName("libelle") val label: String,
        @SerializedName("conditionnement") val packaging: String,
        @SerializedName("prix") val price: Double,
        @SerializedName("prixBarre") val strikethroughPrice: Double?,
        @SerializedName("poidsMinimum") val minWeight: Int?,
        @SerializedName("qteMaxPanier") val maxAmount: Int,
        @SerializedName("capacite") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int,
        @SerializedName("unitMeasure") val measureUnit: String?, // Obsolete ?
        @SerializedName("typeProduit") val type: ProductTypeJson,
        @SerializedName("unitePrixVente") val unitSalesPriceType: UnitSalesPriceTypeJson,
        @SerializedName("images") val imageUrls: List<String>?,
        @SerializedName("stock") val stock: Int,
        @SerializedName("baseUnit") val unitRatio: Int?,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("avantages") val benefits: List<BenefitJson>?,
        @SerializedName("idUnivers") val universeId: Int) {

    data class ProductTypeJson(val code: String, val value: String)
    data class UnitSalesPriceTypeJson(val code: String? = null, val value: String)
    data class MeasureUnitJson(val code: String, @SerializedName("libelle") val label: String)
    data class CountdownDiscountJson(@SerializedName("time_remaining") val countdown: Int, @SerializedName("type_ct_discount") val type: String)
    data class LabelJson(@SerializedName("id") val id: String, @SerializedName("label") val label: String)
    data class InfoJson(@SerializedName("id") val id: String, @SerializedName("picture") val picture: String)
    data class BenefitJson(@SerializedName("categorie") val category: String,
                           @SerializedName("type") val type: String,
                           @SerializedName("valeur") val value: Double?,
                           @SerializedName("remise") val discount: Double,
                           @SerializedName("dateFin") val endDate: String,
                           @SerializedName("quantiteLot") val bundleSize: Int?,
                           @SerializedName("maxDeclenchement") val maxAllowedCount: Int?)
}
