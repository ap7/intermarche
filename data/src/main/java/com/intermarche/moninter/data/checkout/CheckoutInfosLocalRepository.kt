package com.intermarche.moninter.data.checkout

import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class CheckoutInfosLocalRepository(deliveries: GetDeliveriesUseCase.Deliveries
): CheckoutInfosRepository {
    private val data = BehaviorSubject.createDefault(CheckoutData(deliveries))

    override val checkoutDataObservable: Observable<CheckoutData> = data
    override val checkoutData: CheckoutData get() = data.value

    override fun updateData(data: CheckoutData) {
        this.data.onNext(data)
    }
}
