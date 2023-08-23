package com.intermarche.moninter.data.network.product.search

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

@Keep
data class ProductsSearchSuggestionsResponse(
    @SerializedName("familles")
    val families: List<Family>?,
    @SerializedName("produits")
    val products: List<ProductJson>?,
    @SerializedName("propositions")
    val propositions: List<String>?,
)

@Keep
data class Family(
    @SerializedName("idFamille")
    val id: Int,
    @SerializedName("libelle")
    val name: String,
)

data class ProductType(
    @SerializedName("code")
    val code: String?,
    @SerializedName("value")
    val value: String?,
)

data class SingleSellPrice(
    @SerializedName("value")
    val value: String?,
)
