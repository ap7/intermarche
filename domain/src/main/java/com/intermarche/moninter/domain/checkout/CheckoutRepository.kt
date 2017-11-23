package com.intermarche.moninter.domain.checkout

import io.reactivex.Single

interface CheckoutRepository {
    fun getDeliveryMethods(storeId: String): Single<CheckoutMethods>
}