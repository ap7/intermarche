package com.intermarche.moninter.domain.payment

import com.google.gson.annotations.SerializedName
import io.reactivex.Single

interface PaymentRepository {
    fun getCommandValidation(token: String): Single<PaymentValidationResponse>

    fun getPELMeansOfPaymentUrl(meansOfPaymentRequest: MeansOfPaymentRequest): Single<MeansOfPaymentResponse>
}

data class MeansOfPaymentRequest(val lastName: String,
                                 val firstName: String,
                                 val walletId: String)

data class MeansOfPaymentResponse(@SerializedName("redirectURL") val redirectURL: String)
