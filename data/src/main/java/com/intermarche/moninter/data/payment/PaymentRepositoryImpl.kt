package com.intermarche.moninter.data.payment

import com.intermarche.moninter.domain.payment.MeansOfPaymentRequest
import com.intermarche.moninter.domain.payment.MeansOfPaymentResponse
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.domain.payment.PaymentValidationResponse
import io.reactivex.Single

class PaymentRepositoryImpl(val paymentApi: PaymentApi) : PaymentRepository {
    override fun getCommandValidation(token: String): Single<PaymentValidationResponse> {
        return paymentApi.getPaymentValidation(PaymentValidationBody(token))
    }

    override fun getPELMeansOfPaymentUrl(meansOfPaymentRequest: MeansOfPaymentRequest): Single<MeansOfPaymentResponse> {
        return paymentApi.getPELMeansOfPaymentUrl(meansOfPaymentRequest.toRequestJson())
    }
}