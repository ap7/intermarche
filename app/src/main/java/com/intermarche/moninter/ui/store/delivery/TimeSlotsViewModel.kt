package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class TimeSlotsViewModel(private val storeRepository: StoreRepository,
                         private val storesManager: UserStoresManager) {

    fun observeTimeSlots(): Single<DeliveryMethods> {

        return storesManager.getStoreOrError().flatMap { storeRepository.storeTimeSlots(it.id) }
    }
}
