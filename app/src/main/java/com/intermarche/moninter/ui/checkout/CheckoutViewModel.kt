package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.checkout.getFees
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.system.StringResource
import com.intermarche.moninter.utils.Either
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject

class CheckoutViewModel(private val checkoutMethods: CheckoutMethods,
                        val shoppingCartSummary: ShoppingCartSummary,
                        private val userProfile: UserProfile,
                        val form: CheckoutFormModel,
                        var shouldResetCheckoutFlow: Boolean,
                        private val stringResource: StringResource) {

    val sortedAccessModeList: List<AccessMode> = mutableListOf<AccessMode>().apply {
        checkoutMethods.deliveryMethods.apply {
            if (containsKey(AccessMode.DRIVE)) add(AccessMode.DRIVE)
            if (containsKey(AccessMode.PICKUP)) add(AccessMode.PICKUP)
            if (containsKey(AccessMode.DRIVE24)) add(AccessMode.DRIVE24)
            if (containsKey(AccessMode.SHIPPING)) add(AccessMode.SHIPPING)
        }
    }.toList()

    private val deliverySlotObservable = BehaviorSubject.create<TimeSlotInfo>()

    var pickedSlot: TimeSlotInfo? = null
        private set
    var pickedDeliveryMethod: DeliveryMethod? = null
        private set

    var totalPayable: Double = shoppingCartSummary.price
        private set
    private var pickedShippingAddress: Account.Address? = null

    val deliveryMethods = checkoutMethods.deliveryMethods

    val isSingleMode = sortedAccessModeList.size == 1

    val driveDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.DRIVE]
    val drive24DeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.DRIVE24]
    val pickupDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.PICKUP]
    val shippingDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.SHIPPING]

    val isDriveEmptyState = driveDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isDrive24EmptyState = drive24DeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isPickupEmptyState = pickupDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isShippingEmptyState = shippingDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true

    init {
        form.orderPhoneNumber = userProfile.getAccount()!!.cellPhone
    }

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getDriveStore()!!) }
    }

    fun observeSelectedSlot(): Observable<TimeSlotInfo> = deliverySlotObservable

    fun updateSlot(method: AccessMode, timeSlot: DeliveryMethod.TimeSlot) {
        TimeSlotInfo(method, timeSlot, deliveryMethods[method]!!.getFees(timeSlot).map { it.toUiFee(stringResource) }).let {
            pickedSlot = it
            deliverySlotObservable.onNext(it)
        }
    }

    fun updateShippingAddress(address: Account.Address) {
        pickedShippingAddress = address
    }

    fun validate(accessMode: AccessMode): Either<Boolean, Int> {
        val isSlotOk = pickedSlot?.method == accessMode
        val isAddressOk = pickedShippingAddress != null
        return when (accessMode) {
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

    fun pickDeliveryMethod(deliveryMethod: DeliveryMethod) {
        pickedDeliveryMethod = deliveryMethod
        totalPayable += pickedSlot!!.timeSlot.fees + deliveryMethod.volumeFees + deliveryMethod.locationFees
    }

    data class TimeSlotInfo(val method: AccessMode, val timeSlot: DeliveryMethod.TimeSlot, val fees: List<UiFee>)

    class CheckoutFormModel(val country: Account.Country) {
        var orderPhoneNumber: String? = null
    }
}

internal fun DeliveryMethod.isAvailable(amountCart: Double): Boolean = minAmount <= amountCart
