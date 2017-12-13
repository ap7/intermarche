package com.intermarche.moninter.data.network.cart

import com.google.gson.annotations.SerializedName

class ShoppingCartSynchronizeResponse {

    data class ShoppingCartJson(
            @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: String,
            @SerializedName("products") val products: List<ItemJson>) {

        data class ItemJson(
                @SerializedName("product") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int) {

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
                    @SerializedName("productCapacity") val weightVolume: Int,
                    @SerializedName("pviIncrement") val pviIncrement: Int,
                    @SerializedName("unitMeasure") val measureUnit: String?,
                    @SerializedName("productType") val type: com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson,
                    @SerializedName("unitSalesPriceType") val unitSalesPriceType: com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson,
                    @SerializedName("promotionEndDate") val promotionEndDate: String? = null,
                    @SerializedName("image") val imageUrl: String,
                    @SerializedName("stock") val stock: Int?,
                    @SerializedName("baseUnit") val unitRatio: Int,
                    @SerializedName("PRIXTTC_ORIGINE") val priceOrigin: Double? = null,
                    @SerializedName("labels") val labels: List<com.intermarche.moninter.data.network.product.ProductJson.Label>? = null,
                    @SerializedName("infos") val infos: List<com.intermarche.moninter.data.network.product.ProductJson.Info>? = null,
                    @SerializedName("privateData") val privateData: String? = null,
                    @SerializedName("flagStock") val stockFlag: Boolean? = null)
        }
    }
}
