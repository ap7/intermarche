package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import io.reactivex.Single

class TimeSlotsViewModel(private val storeRepository: StoreRepository,
                         private val userProfile: UserProfile) {

    fun observeTimeSlots(): Single<DeliveryMethods> {
        return storeRepository.storeTimeSlots(userProfile.getDriveStore()!!.id)
    }
}
