package com.intermarche.moninter.data.network.product.category

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ProductCategoryResponseJson(
    @SerializedName("categories") val categories: List<ProductCategoryJson>
)

@Keep
data class ProductCategoryJson(
    @SerializedName("id_categorie") val categoryId: Int? = null,
    @SerializedName("libelle") val name: String? = null,
    @SerializedName("image") val imageUrl: String? = null,
    @SerializedName("nb_produits") val productCount: Int? = null,
    @SerializedName("categories") val categories: List<ProductCategoryJson>? = null,
    @SerializedName("images") val images: List<ProductCategoryImageJson>? = null,
    @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null,
    @SerializedName("shopId") val shopId: String? = null
)

@Keep
data class ProductCategoryImageJson(val url: String?, val format: ProductCategoryImageFormat)

@Keep
enum class ProductCategoryImageFormat {
    @SerializedName("Standard")
    STANDARD,

    @SerializedName("Paysage")
    LANDSCAPE,

    @SerializedName("Portrait")
    PORTRAIT,

    @SerializedName("Carré")
    SQUARE
}

fun ProductCategoryJson.getImageSquareUrl(): String? {
    return images?.firstOrNull { it.format == ProductCategoryImageFormat.SQUARE }?.url
}
