package com.intermarche.moninter.domain.checkout.newcheckout

import com.intermarche.moninter.domain.checkout.newcheckout.OfflineOrderResponse.Order

data class OrderResponse(
        val amount: Double?,
        val id: String?,
        val orders: List<Order>?,
        val paymentType: String,
        val storeId: String?,
        val url: String?) {

    //Payement en ligne
    fun isValidOnline(): Boolean {
        return url != null
    }

    //Paymenet à la livraison
    fun isValidOffline(): Boolean {
        return amount != null && id != null && orders != null && storeId != null
    }

}