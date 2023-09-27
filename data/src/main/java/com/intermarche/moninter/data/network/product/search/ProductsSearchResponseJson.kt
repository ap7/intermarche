package com.intermarche.moninter.data.network.product.search

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.category.ContributionTileJson

@Keep
data class ProductsSearchResponseJson(
    @SerializedName("searchResultsMetaData") val metadata: MetadataJson,
    @SerializedName(
        "produits",
        alternate = ["results", "products"],
    ) val products: List<ProductJson>,
    @SerializedName("filtres", alternate = ["filters"]) val filters: List<ProductSearchFilterJson>,
    @SerializedName("editorialTiles") val contributionTiles: List<ContributionTileJson>? = null,
    @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean = false,
    @SerializedName("redirectionShopId") val redirectionShopId: String?,
    @SerializedName("endCapProducts") val endCapProducts: List<EndCapProductJson>? = null,
) {
    @Keep
    data class MetadataJson(
        @SerializedName("resultNbre") val totalProductCount: Int,
        @SerializedName("resultNbrePerPage") val resultsPerPage: Int,
        @SerializedName("currentPage") val currentPage: Int,
        @SerializedName("totalPageNbre") val totalPages: Int,
        @SerializedName("categories") val categories: List<MetadataSearchCategory>? = emptyList(),
    )
}

@Keep
data class MetadataSearchCategory(
    @SerializedName("categoryId") val categoryId: String?,
    @SerializedName("productsCount") val productCount: Int?,
)

@Keep
data class EndCapProductJson(
    @SerializedName("title") val title: String?,
    @SerializedName("blockProduct") val blockProduct: ProductJson,
)
