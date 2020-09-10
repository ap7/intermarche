package com.intermarche.moninter.domain.payment

import io.reactivex.Single

interface PaymentRepository {
    fun getCommandValidation(token: String): Single<PaymentValidationResponse>
}
