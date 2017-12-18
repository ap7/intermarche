package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName

data class ProductSearchFilterJson(@SerializedName("id") val id: Int,
                                   @SerializedName("type") val type: Int,
                                   @SerializedName("libelle") val name: String,
                                   @SerializedName("nbProduits") val productCount: Int)