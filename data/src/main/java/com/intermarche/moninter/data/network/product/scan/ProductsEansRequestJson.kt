package com.intermarche.moninter.data.network.product.scan

import com.google.gson.annotations.SerializedName

class ProductsEansRequestJson(@SerializedName("eans") val productIds: List<String>)
