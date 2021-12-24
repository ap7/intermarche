package com.intermarche.moninter.data.checkout

import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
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
        checkoutData.orderId = orderId
        updateData(checkoutData)
    }

    override fun hasOrderRecap(): Boolean {
        return (FeatureFlippingConfig.isMkpV2Enabled() && checkoutData.orderRecap != null) ||
            checkoutData.orderId != null
    }

    override fun reset() {
        data.onNext(CheckoutData(checkoutData.deliveries, checkoutData.shoppingCartSummary))
    }
}
