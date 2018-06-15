package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

data class ProductsSearchResponseJson(@SerializedName("searchResultsMetaData") val metadata: MetadataJson,
                                      @SerializedName("produits") val products: List<ProductJson>,
                                      @SerializedName("filtres") val filters: List<ProductSearchFilterJson>) {

    data class MetadataJson(@SerializedName("resultNbre") val totalProductCount: Int,
                            @SerializedName("resultNbrePerPage") val resultsPerPage: Int,
                            @SerializedName("currentPage") val currentPage: Int,
                            @SerializedName("totalPageNbre") val totalPages: Int)
}


data class SearchSuggestionJson(@SerializedName("suggestions") val suggestions: List<String>)