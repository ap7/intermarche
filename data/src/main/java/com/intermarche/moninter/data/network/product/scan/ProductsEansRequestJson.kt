package com.intermarche.moninter.data.network.product.scan

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.recommendation.RecommendationScope

class ProductsEansRequestJson(@SerializedName("eans") val productIds: List<String>)
