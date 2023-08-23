package com.intermarche.moninter.domain.payment

import com.google.gson.annotations.SerializedName
import io.reactivex.Single

interface PaymentRepository {
    fun getCommandValidation(token: String): Single<OrderValidationResponse>
}

data class OrderValidationResponse(
    @SerializedName(
        "numeroCommande",
        alternate = ["id"],
    ) val commandId: String,
)
