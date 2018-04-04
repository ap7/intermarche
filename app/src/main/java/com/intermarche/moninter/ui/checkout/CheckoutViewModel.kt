package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.toMaybe
import io.reactivex.subjects.BehaviorSubject
import java.util.Locale

class CheckoutViewModel(private val checkoutMethods: DeliveryMethods,
                        private val checkoutRepository: CheckoutRepository,
                        private val shoppingCartSummary: ShoppingCartSummary,
                        private val userProfile: UserProfile,
                        val form: CheckoutFormModel,
                        var shouldResetCheckoutFlow: Boolean,
                        private val androidResources: AndroidResources) {

    val sortedAccessModeList: List<AccessMode> = mutableListOf<AccessMode>().apply {
        checkoutMethods.deliveryMethods.apply {
            if (containsKey(AccessMode.DRIVE)) add(AccessMode.DRIVE)
            if (containsKey(AccessMode.PICKUP)) add(AccessMode.PICKUP)
            if (containsKey(AccessMode.DRIVE24)) add(AccessMode.DRIVE24)
            if (containsKey(AccessMode.SHIPPING)) add(AccessMode.SHIPPING)
        }
    }.toList()

    private val deliverySlotObservable = BehaviorSubject.create<TimeSlotInfo>()

    var totalPayable: Double = shoppingCartSummary.price
        private set

    val deliveryMethods = checkoutMethods.deliveryMethods

    val isSingleMode = sortedAccessModeList.size == 1

    var fees: List<Fee> = listOf()

    val driveDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.DRIVE]
    val drive24DeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.DRIVE24]
    val pickupDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.PICKUP]
    val shippingDeliveryMethod: DeliveryMethod? = deliveryMethods[Store.AccessMode.SHIPPING]

    val isDriveEmptyState = driveDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isDrive24EmptyState = drive24DeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isPickupEmptyState = pickupDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true
    val isShippingEmptyState = shippingDeliveryMethod?.let { !it.isAvailable(shoppingCartSummary.price) } ?: true

    var orderRecap: OrderRecap? = null

    fun observeBillingAddress(): Observable<BillingAddress> = userProfile.observeAccount()
            .flatMapMaybe { it.address.toMaybe() }

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getDriveStore()!!) }
    }

    fun observeSelectedSlot(): Observable<TimeSlotInfo> = deliverySlotObservable

    fun updateSlot(method: AccessMode, timeSlot: DeliveryMethod.TimeSlot) {
        fees = deliveryMethods[method]!!.getFees(timeSlot)
        TimeSlotInfo(method, timeSlot, fees.map { it.toUiFee(androidResources) }).let {
            form.pickedSlot = it
            deliverySlotObservable.onNext(it)
        }
    }

    fun updateShippingAddress(address: UserAddress) {
        form.pickedShippingAddress = address
    }

    fun validateDeliveryMethod(accessMode: AccessMode): Either<Boolean, Int> {
        val isSlotOk = form.pickedSlot?.method == accessMode
        val isAddressOk = form.pickedShippingAddress != null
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
        form.pickedDeliveryMethod = deliveryMethod
        fees.forEach {
            if (!it.amount.isFree) totalPayable += it.amount.value
        }
    }

    fun paymentSummary(locale: Locale = Locale.getDefault()): UiPaymentSummary = UiPaymentSummary(totalCartLabel = shoppingCartSummary.toPriceLabel(locale),
                                                                                                  totalPayableLabel = PriceFormatter.format(locale, currency, totalPayable),
                                                                                                  fees = fees.map { it.toUiPaymentFee(androidResources) },
                                                                                                  paymentOptions = form.pickedDeliveryMethod!!.paymentsList.map { it.toUiPaymentOption(androidResources) })

    fun orderSummary(locale: Locale = Locale.getDefault()): UiOrderSummary? = orderRecap?.let {
        UiOrderSummary(orderNumber = androidResources.getString(R.string.order_recap_number, it.orderNumber),
                       totalPayableLabel = PriceFormatter.format(locale, currency, totalPayable),
                       cartItemCountLabel = shoppingCartSummary.toItemCountLabel(androidResources),
                       slotLabel = form.pickedSlot!!.toLabel(locale),
                       accessModeLabel = form.pickedSlot!!.method.toLabel(androidResources),
                       accesModeImageRes = form.pickedSlot!!.method.toImageRes(),
                       storeLabel = form.driveStore.tradeNameLabel,
                       storeAddressLabel = form.driveStore.fullAddress,
                       paymentOptionLabel = form.paymentMethod!!.label)
    }

    fun cartFooter(locale: Locale = Locale.getDefault()): UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)

    /**
     * Online payment not supported in MVP1
     */
    fun validatePaymentOption(): Either<Boolean, Int> {
        if (form.paymentMethod == null) return Either(false, 0)
        return if (form.paymentMethod!!.value.type != DeliveryMethod.PaymentOption.Type.ONLINE) {
            Either.OK
        } else {
            Either(false, R.string.payment_validation_error_msg)
        }
    }

    fun observePlacingOrder(): Completable {
        return checkoutRepository.placeOrder(form.toOrderPlacement())
                .map { orderRecap = it }
                .toCompletable()
    }

    class CheckoutFormModel(val driveStore: Store, var orderPhoneNumber: String?, val country: Account.Country) {
        var checkoutInstructions: String? = null
        var orderPhoneOptin: Boolean = false
        var paymentMethod: UiPaymentOption? = null
        var pickedSlot: TimeSlotInfo? = null
        var pickedDeliveryMethod: DeliveryMethod? = null
        /**
         * Shipping addresses not implemented yet
         */
        var pickedShippingAddress: UserAddress? = null
    }

    private fun CheckoutFormModel.toOrderPlacement() = OrderPlacement(
            storeId = driveStore.id,
            deliveryInstruction = checkoutInstructions,
            slotId = pickedSlot!!.timeSlot.id,
            smsInfos = OrderPlacement.SmsInfos(orderPhoneOptin, orderPhoneNumber),
            deliveryMethod = pickedDeliveryMethod!!.deliveryType,
            paymentType = paymentMethod!!.value.type)

}

internal fun DeliveryMethod.isAvailable(amountCart: Double): Boolean = minAmount <= amountCart

data class UiPaymentSummary(val totalCartLabel: String, val totalPayableLabel: String, val fees: List<UiPaymentFee>, val paymentOptions: List<UiPaymentOption>)

data class UiOrderSummary(val orderNumber: String,
                          val totalPayableLabel: String,
                          val cartItemCountLabel: String,
                          val slotLabel: String,
                          val accessModeLabel: String,
                          val accesModeImageRes: Int,
                          val storeLabel: String,
                          val storeAddressLabel: String,
                          val paymentOptionLabel: String)
