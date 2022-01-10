package com.intermarche.moninter.data.checkout

import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class CheckoutInfosLocalRepository(
    private val deliveries: GetDeliveriesUseCase.Deliveries,
    private val shoppingCartSummary: ShoppingCartSummary
) : CheckoutInfosRepository {
    private val data: BehaviorSubject<CheckoutData> =
        BehaviorSubject.createDefault(CheckoutData(deliveries, shoppingCartSummary))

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
        data.onNext(CheckoutData(checkoutData.deliveries, checkoutData.shoppingCartSummary))
    }
}
