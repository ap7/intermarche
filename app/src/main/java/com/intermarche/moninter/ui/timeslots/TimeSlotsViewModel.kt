package com.intermarche.moninter.ui.timeslots

import com.intermarche.moninter.data.network.checkout.toCheckoutMethods
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.Fee
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import io.reactivex.Single

class TimeSlotsViewModel(private val storeApi: StoreApi,
                         private val userProfile: UserProfile) {

    lateinit var checkoutMethods: CheckoutMethods

    val sortedAccessModeList = mutableListOf<AccessMode>()

    var isSingleMode = false

    var fees: List<Fee> = listOf()

    var driveDeliveryMethod: DeliveryMethod? = null
    var drive24DeliveryMethod: DeliveryMethod? = null
    var pickupDeliveryMethod: DeliveryMethod? = null
    var shippingDeliveryMethod: DeliveryMethod? = null

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getDriveStore()!!) }
    }

    fun observeTimeSlots(): Single<CheckoutMethods> {
        return storeApi.storeTimeSlots(userProfile.getDriveStore()!!.id).map {
            it.toCheckoutMethods().apply {
                checkoutMethods = this
                    checkoutMethods.deliveryMethods.apply {
                        if (containsKey(AccessMode.DRIVE)) sortedAccessModeList.add(AccessMode.DRIVE)
                        if (containsKey(AccessMode.PICKUP)) sortedAccessModeList.add(AccessMode.PICKUP)
                        if (containsKey(AccessMode.DRIVE24)) sortedAccessModeList.add(AccessMode.DRIVE24)
                        if (containsKey(AccessMode.SHIPPING)) sortedAccessModeList.add(AccessMode.SHIPPING)
                }
                isSingleMode = sortedAccessModeList.size == 1
                driveDeliveryMethod = checkoutMethods.deliveryMethods[Store.AccessMode.DRIVE]
                drive24DeliveryMethod = checkoutMethods.deliveryMethods[Store.AccessMode.DRIVE24]
                pickupDeliveryMethod = checkoutMethods.deliveryMethods[Store.AccessMode.PICKUP]
                shippingDeliveryMethod = checkoutMethods.deliveryMethods[Store.AccessMode.SHIPPING]
            }
        }
    }
}
