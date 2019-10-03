package com.intermarche.moninter.data.network.favourite

import com.google.gson.annotations.SerializedName

data class ListItemDetailsRequestJson(
        @SerializedName("numeroPage") val page: Int,
        @SerializedName("nombreElementsParPage") val pageSize: Int,
        @SerializedName("tri") val sortCriteria: String,
        @SerializedName("ordreTri") val sortOrder: String,
        @SerializedName("filtres") val filters: List<ListItemDetailsFilterJson> = emptyList())

data class ListItemDetailsFilterJson(@SerializedName("id") val id: Int,
                                     @SerializedName("type") val type: Int,
                                     @SerializedName("libelle") val name: String,
                                     @SerializedName("nombreProduits") val productCount: Int)