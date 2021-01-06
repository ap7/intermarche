package com.intermarche.moninter.data.payment

import com.intermarche.moninter.data.network.checkout.newcheckout.OrderValidationRequestBody
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationResponse
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.PUT

interface PaymentApi {

    @PUT("validate")
    fun getPaymentValidation(@Body orderValidationRequestBody: OrderValidationRequestBody): Single<OrderValidationResponse>

}