package com.intermarche.moninter.data.network.favourite

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.product.Product

data class ProductListRequestJson(@SerializedName("produits") val products: List<ProductItemJson>)

data class ProductItemJson(@SerializedName("ean") val ean: String,
                           @SerializedName("privateData") val privateData: String?,
                           @SerializedName("itemId")val itemId:String?,
                           @SerializedName("quantity") val quantity: Int)

fun Product.toProductItemJson(quantity: Int) = ProductItemJson(
        ean = this.idProduit,
        privateData = this.privateData,
        quantity = quantity,
        itemId = this.itemId
)


