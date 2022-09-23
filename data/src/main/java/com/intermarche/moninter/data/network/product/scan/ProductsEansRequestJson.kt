package com.intermarche.moninter.data.network.product.scan

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ProductsEansRequestJson(@SerializedName("eans") val productIds: List<String>)
