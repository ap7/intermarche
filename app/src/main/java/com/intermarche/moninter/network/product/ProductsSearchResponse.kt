package com.intermarche.moninter.network.product

import com.google.gson.annotations.SerializedName

data class ProductsSearchResponse(@SerializedName("reponse") val metadata: com.intermarche.moninter.network.product.ProductsSearchResponse.Metadata,
                                  @SerializedName("resultats") val results: List<Product>) {

    data class Metadata(@SerializedName("nombreDeResultat") val total: Int)
}