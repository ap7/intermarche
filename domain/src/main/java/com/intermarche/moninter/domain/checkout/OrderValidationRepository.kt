package com.intermarche.moninter.domain.checkout

import io.reactivex.Single

interface OrderValidationRepository {
    fun validateOrder(token: String, rcId: String): Single<OrderData>
}
