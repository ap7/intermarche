package com.intermarche.moninter.data.payment

import com.intermarche.moninter.data.network.checkout.OrderValidationRequestBody
import com.intermarche.moninter.domain.payment.OrderValidationResponse
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.PUT

interface PaymentApi {

    @PUT("payment/v1/payments/validate")
    fun getPaymentValidation(@Body orderValidationRequestBody: OrderValidationRequestBody): Single<OrderValidationResponse>
}
