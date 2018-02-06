package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.data.network.store.delivery.toCheckoutMethods
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import io.reactivex.Single

class TimeSlotsViewModel(private val storeApi: StoreApi,
                         private val userProfile: UserProfile) {

    lateinit var deliveryMethods: DeliveryMethods

    val sortedAccessModeList = mutableListOf<AccessMode>()

    var isSingleMode = false

    var driveDeliveryMethod: DeliveryMethod? = null
    var drive24DeliveryMethod: DeliveryMethod? = null
    var pickupDeliveryMethod: DeliveryMethod? = null
    var shippingDeliveryMethod: DeliveryMethod? = null

    fun observeTimeSlots(): Single<DeliveryMethods> {
        return storeApi.storeTimeSlots(userProfile.getDriveStore()!!.id).map {
            it.toCheckoutMethods().apply {
                    deliveryMethods.apply {
                        if (containsKey(AccessMode.DRIVE)) sortedAccessModeList.add(AccessMode.DRIVE)
                        if (containsKey(AccessMode.PICKUP)) sortedAccessModeList.add(AccessMode.PICKUP)
                        if (containsKey(AccessMode.DRIVE24)) sortedAccessModeList.add(AccessMode.DRIVE24)
                        if (containsKey(AccessMode.SHIPPING)) sortedAccessModeList.add(AccessMode.SHIPPING)

                }
                isSingleMode = sortedAccessModeList.size == 1
                driveDeliveryMethod = deliveryMethods[Store.AccessMode.DRIVE]
                drive24DeliveryMethod = deliveryMethods[Store.AccessMode.DRIVE24]
                pickupDeliveryMethod = deliveryMethods[Store.AccessMode.PICKUP]
                shippingDeliveryMethod = deliveryMethods[Store.AccessMode.SHIPPING]
            }
        }
    }
}
