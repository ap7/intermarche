package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Single

interface DeliveryMethodsRepository {

    fun getDeliveryMethods(storeId: String): Single<DeliveryMethods>

}