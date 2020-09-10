package com.intermarche.moninter.data.payment

import com.intermarche.moninter.domain.payment.PaymentValidationResponse
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.PUT

interface PaymentApi {

    @PUT("validate")
    fun getPaymentValidation(@Body paymentValidationBody: PaymentValidationBody): Single<PaymentValidationResponse>

}