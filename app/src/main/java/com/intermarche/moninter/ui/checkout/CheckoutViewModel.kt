package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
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

    val deliveryMethodsList: List<Int> = mutableListOf<Int>().apply {
        checkoutMethods.deliveryMethods.apply {
            if (containsKey(AccessMode.DRIVE)) add(R.string.delivery_drive_fragment_title)
            if (containsKey(AccessMode.PICKUP)) add(R.string.delivery_pickup_fragment_title)
            if (containsKey(AccessMode.DRIVE24)) add(R.string.delivery_drive24_fragment_title)
            if (containsKey(AccessMode.SHIPPING)) add(R.string.delivery_shipping_fragment_title)
        }
    }.toList()

    private val deliverySlotObservable = BehaviorSubject.create<TimeSlotInfo>()

    private lateinit var pickedSlot: TimeSlotInfo

    val deliveryMethods
        get() = checkoutMethods.deliveryMethods

    fun observeShoppingCart(): Single<Pair<String, Int>> = shoppingCart.asObservable().firstOrError()
            .map { (price, count, _) -> Pair(PriceFormatter.format(locale, currency, price), count) }

    fun isSingleMode(): Boolean = deliveryMethodsList.size == 1

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(localPreferences.getDriveStore()!!) }
    }

    fun observeSelectedSlot(): Observable<TimeSlotInfo> = deliverySlotObservable

    fun updateSlot(timeSlotInfo: TimeSlotInfo) {
        pickedSlot = timeSlotInfo
        deliverySlotObservable.onNext(timeSlotInfo)
    }

    data class TimeSlotInfo(val method: AccessMode, val timeSlot: DeliveryMethod.TimeSlot)
}