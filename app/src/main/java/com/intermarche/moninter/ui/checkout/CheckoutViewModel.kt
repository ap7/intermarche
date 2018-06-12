package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer.SynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.BehaviorSubject
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale

class CheckoutViewModel(private val checkoutMethods: DeliveryMethods,
                        private val checkoutRepository: CheckoutRepository,
                        private val couponRepository: CouponRepository,
                        private val shoppingCartSummary: ShoppingCartSummary,
                        private val shoppingCart: ShoppingCart,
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

    val productCount: Int = shoppingCartSummary.itemCount

    val cumbersomeProducts: List<ShoppingCart.Item> by unsafeLazy {
        checkoutMethods.cartSnapshot.let {
            when (it) {
                is SynchronizedItems.Empty -> emptyList()
                is SynchronizedItems.FilledSynchronizedItems -> it.items.extractCumbersome()
            }
        }
    }

    private val deliverySlotObservable = BehaviorSubject.create<TimeSlotInfo>()

    val cartPrice = shoppingCartSummary.price

    var cashbackAmount: Double = 0.0

    var currentBenefitCode: PaymentBenefit? = null

    val totalPayable: Double
        get() = shoppingCartSummary.price + fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value } - computeReductions()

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
    var orderPaymentRedirection: OrderPaymentRedirection? = null

    var loyaltyBenefitExpirationDate = shoppingCart.getItems().map { item ->
        item.product.benefits.filter { it is LoyaltyCardBenefit }.map { (it as LoyaltyCardBenefit).expirationDate }.min()
    }.firstOrNull()

    fun loyaltyBenefitExpirationItemList(timeSlotStart: ZonedDateTime) = shoppingCart.getItems().filter {
        it.product.benefits.any { benefit -> benefit is LoyaltyCardBenefit && benefit.expirationDate.isBefore(timeSlotStart) }
    }

    fun loyaltyBenefitAmountExpired(timeSlot: ZonedDateTime) =
            loyaltyBenefitExpirationItemList(timeSlot).sumByDouble { (it.product.benefits.first { it is LoyaltyCardBenefit } as LoyaltyCardBenefit).amount * it.quantityIncrementCount }

    fun hasLoyaltyCard() = userProfile.hasLoyaltyCard()

    //================================================
    // Fields observer
    //================================================

    fun observeDriveStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getDriveStore()!!) }
    }


    fun observeSelectedSlot(): Observable<TimeSlotInfo> = deliverySlotObservable

    fun observePlacingOrder(): Completable {
        return checkoutRepository.placeOrder(form.toOrderPlacement())
                .map { orderRecap = it }
                .toCompletable()
    }

    fun observePlacingOrderWithPayment(): Completable {
        return checkoutRepository.placeOrderWithPayment(form.toOrderPlacement())
                .map { orderPaymentRedirection = it }
                .toCompletable()
    }

    //================================================
    // Form update
    //================================================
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

    fun updateDeliveryMethod(deliveryMethod: DeliveryMethod) {
        form.pickedDeliveryMethod = deliveryMethod
    }

    fun paymentSummary(): UiPaymentSummary {
        return UiPaymentSummary(paymentOptions = form.pickedDeliveryMethod!!.paymentsList.map { it.toUiPaymentOption(androidResources) })
    }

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

    fun deleteCumbersomeProducts() {
        if (cumbersomeProducts.isNotEmpty()) shoppingCart.delete(cumbersomeProducts.map { it.product }, true)
    }

    fun cartFooter(locale: Locale = Locale.getDefault()): UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)

    //================================================
    // Validation
    //================================================

    fun validateDeliveryMethod(accessMode: AccessMode): Either<Boolean, Int> {
        val isSlotOk = form.pickedSlot?.method == accessMode
        val isAddressOk = form.pickedShippingAddress != null
        return when (accessMode) {
            Store.AccessMode.DRIVE,
            Store.AccessMode.PICKUP -> if (isSlotOk) return Either.OK else Either(false, R.string.delivery_fragment_validation_err_slot)
            Store.AccessMode.DRIVE24 -> if (cumbersomeProducts.isEmpty()) {
                if (isSlotOk) return Either.OK else Either(false, R.string.delivery_fragment_validation_err_slot)
            } else {
                Either(false, R.string.delivery_fragment_validation_err_cumbersome)
            }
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

    fun validatePaymentOption(): Either<Boolean, Int> {
        if (form.paymentMethod == null) return Either(false, 0)
        return Either.OK
    }

    fun validatePaymentCard(): Either<Boolean, Int> {
        if (form.paymentMethod?.value?.type == DeliveryMethod.PaymentOption.Type.ONLINE && form.paymentCard == null) {
            return Either(false, 0)
        }
        return Either.OK
    }

    fun isOnlinePayment() = form.paymentMethod?.value?.type == DeliveryMethod.PaymentOption.Type.ONLINE


    //================================================
    // Form
    //================================================

    class CheckoutFormModel(val driveStore: Store, var orderPhoneNumber: String?, val country: Account.Country) {
        var checkoutInstructions: String? = null
        var orderPhoneOptin: Boolean = false
        var paymentMethod: UiPaymentOption? = null
        var paymentCard: PaymentCard? = null
        var pickedSlot: TimeSlotInfo? = null
        var pickedDeliveryMethod: DeliveryMethod? = null
        /**
         * Shipping addresses not implemented yet
         */
        var pickedShippingAddress: UserAddress? = null
        var useCoupons: Boolean = false
    }

    private fun CheckoutFormModel.toOrderPlacement() = OrderPlacement(
            storeId = driveStore.id,
            deliveryInstruction = checkoutInstructions,
            slotId = pickedSlot!!.timeSlot.id,
            smsInfos = OrderPlacement.SmsInfos(orderPhoneOptin, orderPhoneNumber),
            deliveryMethod = pickedDeliveryMethod!!.deliveryType,
            paymentType = paymentMethod!!.value.type,
            usingLoyalty = cashbackAmount,
            discountCode = currentBenefitCode?.code,
            paymentCard = paymentCard,
            usedCreditNote = useCoupons)

    //TODO: Test
    private fun computeReductions() = cashbackAmount + (currentBenefitCode?.reductionAmount()
            ?: .0)


    // TODO : Test
    var userCoupons: List<StoreCoupons> = emptyList()

    /* ****************************************
     * Lifecycle
     * ****************************************/
    private val compositeDisposable = CompositeDisposable()

    init {
        userProfile.getAuthProfile()?.accountId?.let { userId ->
            compositeDisposable += couponRepository.getCoupons(userId)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.io())
                    .subscribe({ userCoupons = it },
                               Timber::e)
        }
    }

    fun tearDown() {
        compositeDisposable.clear()
    }

}

//TODO : Test
fun PaymentBenefit.reductionAmount() = if (isImmediate) (this as BenefitCode.DiscountBenefit).discountAmount else .0

internal fun DeliveryMethod.isAvailable(amountCart: Double): Boolean = minAmount <= amountCart

fun Collection<ShoppingCart.Item>.extractCumbersome(): List<ShoppingCart.Item> {
    return filter { it.product.isCumbersome }
}

data class UiPaymentSummary(val paymentOptions: List<UiPaymentOption>)

data class UiOrderSummary(val orderNumber: String,
                          val totalPayableLabel: String,
                          val cartItemCountLabel: String,
                          val slotLabel: String,
                          val accessModeLabel: String,
                          val accesModeImageRes: Int,
                          val storeLabel: String,
                          val storeAddressLabel: String,
                          val paymentOptionLabel: String)
