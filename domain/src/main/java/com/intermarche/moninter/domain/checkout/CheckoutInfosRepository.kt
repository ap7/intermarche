package com.intermarche.moninter.domain.checkout

import io.reactivex.Observable

interface CheckoutInfosRepository {

    val checkoutDataObservable: Observable<CheckoutData>
    val checkoutData: CheckoutData

    fun updateData(data: CheckoutData)

    fun setOrderRecap(orderData: OrderData?, orderId: String? = null)
    fun hasOrderRecap(): Boolean
    fun reset()
}
