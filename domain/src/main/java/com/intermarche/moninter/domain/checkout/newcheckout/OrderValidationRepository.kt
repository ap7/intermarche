package com.intermarche.moninter.domain.checkout.newcheckout

import io.reactivex.Single

interface OrderValidationRepository {
    fun validateOrder(token: String, rcId: String): Single<OrderData>
}
