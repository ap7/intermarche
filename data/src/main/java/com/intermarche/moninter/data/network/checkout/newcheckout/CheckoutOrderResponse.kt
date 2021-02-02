package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.annotations.SerializedName

data class OrderResponseJson(
        @SerializedName("amount") val amount: Double?,
        @SerializedName("url") val url: String?,
        @SerializedName("id") val id: String?,
        @SerializedName("orders") val orders: List<Order>?,
        @SerializedName("paymentType") val paymentType: String,
        @SerializedName("storeId") val storeId: String?
) {
    data class Order(
            @SerializedName("amount") val amount: Double,
            @SerializedName("backOfficeOrderId") val backOfficeOrderId: String,
            @SerializedName("catalog") val catalog: String,
            @SerializedName("id") val id: String,
            @SerializedName("seller") val seller: Seller,
            @SerializedName("status") val status: String
    )


    data class Seller(
            @SerializedName("id") val id: String,
            @SerializedName("name") val name: String)
}
