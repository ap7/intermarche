package com.intermarche.moninter.data.network.product

import com.google.gson.annotations.SerializedName

data class ProductJson(
        @SerializedName("productId") val productId: String?,
        @SerializedName("productEan13") val ean13: String,
        @SerializedName("productItm8") val itm8: String?,
        @SerializedName("brand") val brand: String?,
        @SerializedName("shortLabel") val label: String,
        @SerializedName("packaging") val packaging: String,
        @SerializedName("price") val price: Double,
        @SerializedName("priceNoVat") val priceNoVat: Double? = 0.0,
        @SerializedName("vatRate") val vatRate: Double = 0.0,
        @SerializedName("minAmount") val minAmount: Int,
        @SerializedName("maxAmount") val maxAmount: Int,
        @SerializedName("productCapacity") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int,
        @SerializedName("unitMeasure") val measureUnit: String?,
        @SerializedName("productType") val type: ProductTypeJson,
        @SerializedName("unitSalesPriceType") val unitSalesPriceType: UnitSalesPriceTypeJson,
        @SerializedName("promotionEndDate") val promotionEndDate: String? = null,
        @SerializedName("image") val imageUrl: String,
        @SerializedName("stock") val stock: Int?,
        @SerializedName("baseUnit") val unitRatio: Int,
        @SerializedName("PRIXTTC_ORIGINE") val priceOrigin: Double? = null,
        @SerializedName("labels") val labels: List<Label>? = null,
        @SerializedName("infos") val infos: List<Info>? = null,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("flagStock") val stockFlag: Boolean? = null) {

    data class ProductTypeJson(val code: String, val value: String)
    data class UnitSalesPriceTypeJson(val code: String? = null, val value: String)
    data class MeasureUnitJson(val code: String, @SerializedName("libelle") val label: String)
    data class CountdownDiscount(@SerializedName("time_remaining") val countdown: Int, @SerializedName("type_ct_discount") val type: String)
    data class Label(@SerializedName("id") val id: String, @SerializedName("label") val label: String)
    data class Info(@SerializedName("id") val id: String, @SerializedName("picture") val picture: String)
}
