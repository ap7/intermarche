package com.intermarche.moninter.network.product

import com.google.gson.annotations.SerializedName

data class ProductsSearchResponse(@SerializedName("reponse") val metadata: ProductsSearchResponse.Metadata,
                                  @SerializedName("resultats") val results: List<ProductJson>) {

    data class Metadata(@SerializedName("nombreDeResultat") val total: Int,
                        @SerializedName("nombreDeResultatParPage") val resultsPerPage: Int,
                        @SerializedName("pageCourrante") val currentPage: Int,
                        @SerializedName("currency") val currency: String)
}