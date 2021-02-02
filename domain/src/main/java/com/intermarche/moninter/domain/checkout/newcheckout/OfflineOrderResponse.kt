package com.intermarche.moninter.domain.checkout.newcheckout

data class OfflineOrderResponse(
        val amount: Double,
        val id: String,
        val orders: List<Order>,
        val paymentType: String,
        val storeId: String
) {


    data class Order(
            val amount: Double,
            val backOfficeOrderId: String,
            val catalog: String,
            val id: String,
            val seller: Seller,
            val status: String
    )


    data class Seller(
            val id: String,
            val name: String)

}