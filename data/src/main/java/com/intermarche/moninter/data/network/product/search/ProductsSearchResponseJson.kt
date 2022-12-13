package com.intermarche.moninter.data.network.product.search

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductsSearchResponseJson(
    @SerializedName("searchResultsMetaData") val metadata: MetadataJson,
    @SerializedName(
        "produits",
        alternate = ["results", "products"]
    ) val products: List<ProductJson>,
    @SerializedName("filtres", alternate = ["filters"]) val filters: List<ProductSearchFilterJson>,
    @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean = false,
    @SerializedName("redirectionShopId") val redirectionShopId: String?
) : Parcelable {
    @Parcelize
    @Keep
    data class MetadataJson(
        @SerializedName("resultNbre") val totalProductCount: Int,
        @SerializedName("resultNbrePerPage") val resultsPerPage: Int,
        @SerializedName("currentPage") val currentPage: Int,
        @SerializedName("totalPageNbre") val totalPages: Int,
        @SerializedName("categories") val categories: List<MetadataSearchCategory>? = emptyList()
    ) : Parcelable
}

@Parcelize
@Keep
data class MetadataSearchCategory(
    @SerializedName("categoryId") val categoryId: String?,
    @SerializedName("productsCount") val productCount: Int?
) : Parcelable
