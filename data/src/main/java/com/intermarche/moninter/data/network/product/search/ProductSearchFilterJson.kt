package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName

class ProductSearchFilterJson(@SerializedName("type") val type: Int,
                              @SerializedName("id") val id: Int,
                              @SerializedName("libelle") val name: String,
                              @SerializedName("nbProduits") val productCount: Int)