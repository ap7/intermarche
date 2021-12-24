package com.intermarche.moninter.data.network.order.entity

data class CancelMkpOrderRequest(val items: List<CancelMkpItemRequest>)

data class CancelMkpItemRequest(val id: String, val price: Double, val quantity: Int)
