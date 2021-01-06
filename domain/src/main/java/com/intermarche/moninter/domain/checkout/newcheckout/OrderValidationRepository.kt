package com.intermarche.moninter.domain.checkout.newcheckout

import com.google.gson.annotations.SerializedName
import io.reactivex.Single

interface OrderValidationRepository {
    fun validateOrder(token: String, rcId: String): Single<OrderValidationResponse>
}

data class OrderValidationResponse(@SerializedName("numeroCommande", alternate = ["id"]) val commandId: String)