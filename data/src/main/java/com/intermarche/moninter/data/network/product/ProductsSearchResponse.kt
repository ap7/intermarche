package com.intermarche.moninter.data.network.product

import com.google.gson.annotations.SerializedName

data class ProductsSearchResponse(@SerializedName("searchResultsMetaData") val metadata: Metadata,
                                  @SerializedName("results") val results: List<ProductJson>) {

    data class Metadata(@SerializedName("resultNbre") val total: Int,
                        @SerializedName("resultNbrePerPage") val resultsPerPage: Int,
                        @SerializedName("currentPage") val currentPage: Int,
                        @SerializedName("totalPageNbre") val totalPages: String)
}
