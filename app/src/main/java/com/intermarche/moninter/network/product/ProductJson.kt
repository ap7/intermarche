package com.intermarche.moninter.network.product

import com.google.gson.annotations.SerializedName

data class ProductJson(
        @SerializedName("EAN13") val ean13: String,
        @SerializedName("MARQUE") val brand: String?,
        @SerializedName("LIBELLECOURT") val label: String,
        @SerializedName("CONDITIONNEMENT") val conditioning: String,
        @SerializedName("POIDSVOLUME") val weightVolume: Int?,
        @SerializedName("PRIXTTC") val price: Double,
        @SerializedName("PRIXTTC_ORIGINE") val priceOrigin: Double? = null,
        @SerializedName("QUANTITEMIN") val minQuantity: Int,
        @SerializedName("QUANTITEMAX") val maxQuantity: Int,
        @SerializedName("PVI") val pvi: Int = 1,
        @SerializedName("QTESTK") val stock: Int,
        @SerializedName("UNITEMESURE") val measureUnit: MeasureUnitJson,
        @SerializedName("id_type_produit") val type: ProductTypeJson,
        @SerializedName("id_type_unite_prix_vente") val priceType: PriceTypeJson,
        @SerializedName("unite_de_base") val unitRatio: Int,
        @SerializedName("labels") val labels: List<Label>? = null,
        @SerializedName("infos") val infos: List<Info>? = null,
        @SerializedName("COUNTDOWNDISCOUNT") val countdownDiscount: CountdownDiscount? = null,
        @SerializedName("IMAGE") val imageUrl: String) {

    data class ProductTypeJson(val code: String)
    data class PriceTypeJson(@SerializedName("libelle") val label: String)
    data class MeasureUnitJson(val code: String, @SerializedName("libelle") val label: String)
    data class CountdownDiscount(@SerializedName("time_remaining") val countdown: Int, @SerializedName("type_ct_discount") val type: String)
    data class Label(@SerializedName("id") val id: String, @SerializedName("label") val label: String)
    data class Info(@SerializedName("id") val id: String, @SerializedName("picture") val picture: String)
}