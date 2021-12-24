package com.intermarche.moninter.domain.checkout.newcheckout

data class OnlineOrderResponse(val paymentType: String, val url: String) : OrderContractOnline
