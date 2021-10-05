package com.intermarche.moninter.data.network.product.scan

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.details.ProductDetailsJson

class ScanHistoryResponseJson(@SerializedName("products") val products: List<ProductDetailsJson>)
