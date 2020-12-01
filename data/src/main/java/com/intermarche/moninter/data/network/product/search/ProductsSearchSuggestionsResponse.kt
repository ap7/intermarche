package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson


data class ProductsSearchSuggestionsResponse(
        @SerializedName("familles")
        val families: List<Family>?,
        @SerializedName("produits")
        val products: List<ProductJson>?,
        @SerializedName("propositions")
        val propositions: List<String>?
)

data class Family(
        @SerializedName("idFamille")
        val id: Int,
        @SerializedName("libelle")
        val name: String
)

data class Advantages(
        @SerializedName("categorie")
        val category: String?,
        @SerializedName("dateDebut")
        val startDate: String?,
        @SerializedName("dateFin")
        val endDate: String?,
        @SerializedName("maxDeclenchement")
        val maxTriggers: Int?,
        @SerializedName("remise")
        val discount: Double?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("valeur")
        val value: Int?
)

data class ProductType(
        @SerializedName("code")
        val code: String?,
        @SerializedName("value")
        val value: String?
)

data class SingleSellPrice(
        @SerializedName("value")
        val value: String?
)