package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.getMkpPackages
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Observable
import kotlinx.android.parcel.Parcelize

class GetDeliveriesUseCase(private val deliveryMethodsRepository: DeliveryMethodsRepository,
                           private val deliveriesRepository: DeliveriesRepository) {
    fun getDeliveries(storeId: String): Observable<Deliveries> {
        return if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            deliveriesRepository.getDeliveries(storeId)

                    .flatMapObservable { filledSynchronizedItems ->
                        Observable.just(Deliveries(itmDeliveryMethods = filledSynchronizedItems.getTimeSlots(),
                                                   mkpDeliveryMethods = filledSynchronizedItems.getMkpPackages()))
                    }
        } else deliveryMethodsRepository.getDeliveryMethods(storeId)
                .flatMapObservable { itmDeliveryMethods ->
                    Observable.just(Deliveries(itmDeliveryMethods = itmDeliveryMethods))
                }
    }

    @Parcelize
    class Deliveries(val itmDeliveryMethods: DeliveryMethods? = null,
                     val mkpDeliveryMethods: Map<CartSeller, List<Package>>? = null
    ) : Parcelable
}

fun Deliveries.isNull() : Boolean {
    return itmDeliveryMethods == null && mkpDeliveryMethods == null
}