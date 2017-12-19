package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

data class ProductsSearchResponse(@SerializedName("searchResultsMetaData") val metadata: Metadata,
                                  @SerializedName("produits") val products: List<ProductJson>,
                                  @SerializedName("filtres") val filters: List<ProductSearchFilterJson>) {

    data class Metadata(@SerializedName("resultNbre") val totalProductCount: Int,
                        @SerializedName("resultNbrePerPage") val resultsPerPage: Int,
                        @SerializedName("currentPage") val currentPage: Int,
                        @SerializedName("totalPageNbre") val totalPages: Int)
}
