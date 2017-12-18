package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.utils.Either
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject

class CheckoutViewModel(private val checkoutMethods: CheckoutMethods,
                        val shoppingCartSummary: ShoppingCartSummary,
                        private val localPreferences: LocalPreferences,
                        var shouldResetCheckoutFlow: Boolean) {

    val sortedDeliveryMethodList: List<AccessMode> = mutableListOf<AccessMode>().apply {
        checkoutMethods.deliveryMethods.apply {
            if (containsKey(AccessMode.DRIVE)) add(AccessMode.DRIVE)
            if (containsKey(AccessMode.PICKUP)) add(AccessMode.PICKUP)
            if (containsKey(AccessMode.DRIVE24)) add(AccessMode.DRIVE24)
            if (containsKey(AccessMode.SHIPPING)) add(AccessMode.SHIPPING)
        }
    }.toList()

    private val deliverySlotObservable = BehaviorSubject.create<TimeSlotInfo>()

    private var pickedSlot: TimeSlotInfo? = null
    private var pickedShippingAddress: Account.Address? = null

    val deliveryMethods
        get() = checkoutMethods.deliveryMethods

    val isSingleMode: Boolean
        get() = sortedDeliveryMethodList.size == 1

    val isDriveEmptyState = driveDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isDrive24EmptyState = drive24DeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isPickupEmptyState = pickupDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isShippingEmptyState = shippingDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true

    val driveDeliveryMethod: DeliveryMethod?
        get() = deliveryMethods[Store.AccessMode.DRIVE]

    val drive24DeliveryMethod: DeliveryMethod?
        get() = deliveryMethods[Store.AccessMode.DRIVE24]

    val pickupDeliveryMethod: DeliveryMethod?
        get() = deliveryMethods[Store.AccessMode.PICKUP]

    val shippingDeliveryMethod: DeliveryMethod?
        get() = deliveryMethods[Store.AccessMode.SHIPPING]

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(localPreferences.getDriveStore()!!) }
    }

    fun observeSelectedSlot(): Observable<TimeSlotInfo> = deliverySlotObservable

    fun updateSlot(timeSlotInfo: TimeSlotInfo) {
        pickedSlot = timeSlotInfo
        deliverySlotObservable.onNext(timeSlotInfo)
    }

    fun updateShippingAddress(address: Account.Address) {
        pickedShippingAddress = address
    }

    data class TimeSlotInfo(val method: AccessMode, val timeSlot: DeliveryMethod.TimeSlot)

    fun validate(activeTabIndex: Int): Either<Boolean, Int> {
        val isSlotOk = pickedSlot?.method == sortedDeliveryMethodList[activeTabIndex]
        val isAddressOk = pickedShippingAddress != null
        return when (sortedDeliveryMethodList[activeTabIndex]) {
            Store.AccessMode.DRIVE,
            Store.AccessMode.DRIVE24,
            Store.AccessMode.PICKUP -> if (isSlotOk) return Either.OK else Either(false, R.string.delivery_fragment_validation_err_slot)
            AccessMode.SHIPPING ->
                if (isSlotOk && isAddressOk) {
                    return Either.OK
                } else {
                    when {
                        isSlotOk -> Either(false, R.string.delivery_fragment_validation_err_address)
                        isAddressOk -> Either(false, R.string.delivery_fragment_validation_err_slot)
                        else -> Either(false, R.string.delivery_fragment_validation_err_address_and_slot)
                    }
                }
        }
    }

}

internal fun DeliveryMethod.isAvailable(amountCart: Double): Boolean = minAmount <= amountCart
