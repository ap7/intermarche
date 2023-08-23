package com.intermarche.moninter.data.network.product.shops

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ShopGaleriesJson(
    @SerializedName("galeries") val galleries: List<ShopGalleryJson>,
)

@Keep
data class ShopGalleryJson(
    @SerializedName("id") val id: String,
    @SerializedName("libelle") val title: String,
    @SerializedName("description") val text: String,
    @SerializedName("image") val imageUrl: String?,
    @SerializedName("boutiques") val shops: List<ShopLightJson>?,
)
