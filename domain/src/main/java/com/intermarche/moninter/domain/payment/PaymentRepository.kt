package com.intermarche.moninter.domain.payment

import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationResponse
import io.reactivex.Single

interface PaymentRepository {
    fun getCommandValidation(token: String): Single<OrderValidationResponse>
}
