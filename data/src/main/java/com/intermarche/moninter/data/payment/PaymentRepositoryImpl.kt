package com.intermarche.moninter.data.payment

import com.intermarche.moninter.data.network.checkout.newcheckout.OrderValidationRequestBody
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationResponse
import com.intermarche.moninter.domain.payment.PaymentRepository
import io.reactivex.Single

class PaymentRepositoryImpl(val paymentApi: PaymentApi) : PaymentRepository {
    override fun getCommandValidation(token: String): Single<OrderValidationResponse> {
        return paymentApi.getPaymentValidation(OrderValidationRequestBody(token))
    }
}