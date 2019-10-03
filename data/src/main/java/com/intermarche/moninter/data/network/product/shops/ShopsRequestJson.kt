package com.intermarche.moninter.data.network.product.shops

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.search.ProductSearchFilterJson
import com.intermarche.moninter.data.network.product.search.ProductsSearchResponseJson

data class ShopsLightJson(@SerializedName("boutiques") val shops: List<ShopLightJson>)

data class ShopLightJson(
        @SerializedName("id") val shopId: String,
        @SerializedName("description") val description: String?,
        @SerializedName("images") val imageUrls: ShopImages?,
        @SerializedName("titre") val title: String)

data class ShopImages(@SerializedName("boutiqueFond") val shopHeader: String?,
                      @SerializedName("principale") val shopMain: String?)

data class ShopJson(
        @SerializedName("id") val shopId: String,
        @SerializedName("titre") val title: String,
        @SerializedName("description") val description: String?,
        @SerializedName("rubriques") val categories: List<CategoryLightJson>,
        @SerializedName("produits") val defaultCategoryProducts: List<ProductJson>,
        @SerializedName("images") val imageUrls: ShopImages?) {

    data class CategoryLightJson(@SerializedName("id") val id: String,
                                 @SerializedName("libelle") val title: String,
                                 @SerializedName("nbProduits") val productsCount: Int = 0)

    data class CategoryJson(
            @SerializedName("id") val id: String,
            @SerializedName("titre") val title: String,
            @SerializedName("produits") val products: List<ProductJson>? = emptyList(),
            @SerializedName("filtres") val filters: List<ProductSearchFilterJson>? = emptyList(),
            @SerializedName("searchResultsMetaData") val metadata: ProductsSearchResponseJson.MetadataJson?)
}

