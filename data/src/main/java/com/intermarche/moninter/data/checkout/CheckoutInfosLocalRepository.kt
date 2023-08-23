package com.intermarche.moninter.data.checkout

import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class CheckoutInfosLocalRepository(
    deliveries: Deliveries,
    commercialGameIds: List<Int>,
) : CheckoutInfosRepository {
    private val data: BehaviorSubject<CheckoutData> =
        BehaviorSubject.createDefault(
            CheckoutData(
                deliveries = deliveries,
                commercialGameIds = commercialGameIds,
            ),
        )

    override val checkoutDataObservable: Observable<CheckoutData> = data
    override val checkoutData: CheckoutData get() = data.value!!

    override fun updateData(data: CheckoutData) {
        this.data.onNext(data)
    }

    override fun setOrderRecap(orderData: OrderData?, orderId: String?) {
        checkoutData.orderRecap = orderData
        updateData(checkoutData)
    }

    override fun hasOrderRecap(): Boolean {
        return checkoutData.orderRecap != null
    }

    override fun reset() {
        data.onNext(
            CheckoutData(
                deliveries = checkoutData.deliveries,
                commercialGameIds = checkoutData.commercialGameIds,
            ),
        )
    }
}
