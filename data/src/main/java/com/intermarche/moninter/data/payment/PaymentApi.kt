package com.intermarche.moninter.data.payment

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.payment.MeansOfPaymentRequest
import com.intermarche.moninter.domain.payment.MeansOfPaymentResponse
import com.intermarche.moninter.domain.payment.PaymentValidationResponse
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT

interface PaymentApi {

    @PUT("validate")
    fun getPaymentValidation(@Body paymentValidationBody: PaymentValidationBody): Single<PaymentValidationResponse>

    @POST("manageMeansOfPayment")
    fun getPELMeansOfPaymentUrl(@Body meansOfPaymentRequestJson: MeansOfPaymentRequestJson): Single<MeansOfPaymentResponse>
}


data class MeansOfPaymentRequestJson(@SerializedName("lastName") val lastName: String,
                                     @SerializedName("firstName") val firstName: String,
                                     @SerializedName("walletId") val walletId: String,
                                     @SerializedName("contractsNumber") val contractsNumber: List<String> = listOf("RCT5_6583_CB", "RCT5_6583_AMEX"))


fun MeansOfPaymentRequest.toRequestJson() = MeansOfPaymentRequestJson(lastName, firstName, walletId)
