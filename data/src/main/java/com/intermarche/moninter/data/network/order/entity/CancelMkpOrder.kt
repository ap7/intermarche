package com.intermarche.moninter.data.network.order.entity

import androidx.annotation.Keep

@Keep
data class CancelMkpOrderRequest(val items: List<CancelMkpItemRequest>)

@Keep
data class CancelMkpItemRequest(val id: String, val price: Double, val quantity: Int)
