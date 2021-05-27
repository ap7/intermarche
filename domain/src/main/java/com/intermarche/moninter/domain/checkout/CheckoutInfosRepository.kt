package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import io.reactivex.Observable

interface CheckoutInfosRepository {

    val checkoutDataObservable: Observable<CheckoutData>
    val checkoutData: CheckoutData

    fun updateData(data: CheckoutData)

    fun setOrderRecap(orderData: OrderData?, orderId: String? = null)
    fun storeData()
    fun clearStoredData()

    fun reset()
}
