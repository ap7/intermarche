package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import java.util.Locale

class CheckoutViewModel(private val checkoutMethods: CheckoutMethods,
                        private val shoppingCart: ShoppingCart,
                        private val localPreferences: LocalPreferences,
                        private val locale: Locale,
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

    fun observeShoppingCart(): Single<Pair<String, Int>> = shoppingCart.asObservable().firstOrError()
            .map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }

    fun isSingleMode(): Boolean = sortedDeliveryMethodList.size == 1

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