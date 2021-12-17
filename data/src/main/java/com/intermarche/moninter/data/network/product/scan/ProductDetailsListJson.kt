package com.intermarche.moninter.data.network.product.scan

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.details.ProductDetailsJson

class ProductDetailsListJson(@SerializedName("products") val products: List<ProductDetailsJson>)
