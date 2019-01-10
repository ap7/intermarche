package com.intermarche.moninter.data.network.product.shops

import com.google.gson.annotations.SerializedName

data class ShopGaleriesJson(
        @SerializedName("galeries") val galleries: List<ShopGalleryJson>
)

data class ShopGalleryJson(
        @SerializedName("id") val id: String,
        @SerializedName("libelle") val title: String,
        @SerializedName("description") val text: String,
        @SerializedName("image") val imageUrl: String,
        @SerializedName("boutiques") val shops: List<ShopLightJson>
)