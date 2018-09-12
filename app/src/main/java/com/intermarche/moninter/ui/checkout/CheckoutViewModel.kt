package com.intermarche.moninter.ui.checkout

import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecapWithCartItemSnap
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.domain.store.delivery.toSortedList
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale

class CheckoutViewModel(private var checkoutMethods: DeliveryMethods,
                        private val checkoutRepository: CheckoutRepository,
                        private val couponRepository: CouponRepository,
                        private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                        private val storeRepository: StoreRepository,
                        val shoppingCartSummary: ShoppingCartSummary,
                        private val shoppingCart: ShoppingCart,
                        private val userProfile: UserProfile,
                        private val storesManager: UserStoresManager,
                        private val androidResources: AndroidResources,
                        country: Account.Country) {

    val form = CheckoutFormModel(orderPhoneNumber = userProfile.getAccount()!!.cellPhone,
                                 country = country)

    /**
     * Need to be a calculated val because [checkoutMethods]
     * can change after delivery address change
     */
    val sortedDeliveryMethodList: List<DeliveryMethod>
        get() = checkoutMethods.toSortedList()

    val productCount: Int = shoppingCartSummary.itemCount

    val cumbersomeProducts = checkoutMethods.cartItems.extractCumbersome()

    val cartAmount = shoppingCartSummary.price

    var cashbackAmount: Double = 0.0

    var currentBenefitCode: PaymentBenefit? = null

    val totalPayable: Double
        get() = shoppingCartSummary.price + fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value } - computeReductions()

    val isSingleMode = sortedDeliveryMethodList.size == 1

    var fees: List<Fee> = listOf()

    var orderRecapWithCartItemSnap: OrderRecapWithCartItemSnap? = null // The cart and total price is a snap we get locally and not from the WS.

    var orderPaymentRedirection: OrderPaymentRedirection? = null

    var pickedShippingAddress: UserAddress? = null

    var shippingInstructions: String? = null

    var shippingInstructionsSwitch: Boolean = true

    val useCashback: Boolean
        get() = cashbackAmount > 0


    var loyaltyBenefitExpirationDate = shoppingCart.getItems().mapNotNull { item ->
        item.product.benefits.filter { it is LoyaltyCardBenefit }
                .map { (it as LoyaltyCardBenefit).expirationDate }.min()
    }.min()//TODO Test unitaire CF PR 694

    fun loyaltyBenefitExpirationItemList(timeSlotStart: ZonedDateTime) = shoppingCart.getItems().filter {
        it.product.benefits.any { benefit -> benefit is LoyaltyCardBenefit && benefit.expirationDate.isBefore(timeSlotStart) }
    }

    fun loyaltyBenefitAmountExpired(timeSlot: ZonedDateTime) =
            loyaltyBenefitExpirationItemList(timeSlot).sumByDouble { (it.product.benefits.first { it is LoyaltyCardBenefit } as LoyaltyCardBenefit).amount * it.quantityIncrementCount }

    fun hasLoyaltyCard() = userProfile.hasLoyaltyCard()

    //================================================
    // Operations
    //================================================

    fun observeDriveStore(): Single<Store> = storesManager.getStoreOrError()

    fun observePlacingOrder(): Completable {
        return storesManager.getStoreOrError()
                .flatMap {
                    checkoutRepository.placeOrder(form.toOrderPlacement(it.id))
                }.map { orderRecapWithCartItemSnap = it }
                .toCompletable()
    }

    fun observePlacingOrderWithPayment(): Completable {
        return storesManager.getStoreOrError()
                .flatMap {
                    checkoutRepository.placeOrderWithPayment(form.toOrderPlacement(it.id))
                }
                .map { orderPaymentRedirection = it }
                .toCompletable()
    }

    //TODO: Test
    fun updateAddressWithShippingInstructions(): Completable {
        return pickedShippingAddress?.let {
            upsertShippingAddressInteractor.execute(
                    id = it.id,
                    label = it.label,
                    isMainAddress = it.isMainAddress,
                    addressInfo = it.addressInfo.copy(adviceForDeliveryMan = shippingInstructions))
        } ?: Completable.complete() //Should this error be handled at the form validation step
    }


    //================================================
    // Form update
    //================================================

    fun updateSlot(method: DeliveryMethod, timeSlot: DeliveryMethod.TimeSlot) {
        fees = method.getFees(timeSlot)
        form.pickedSlot = TimeSlotInfo(method.accessMode, timeSlot, fees.map { it.toUiFee(androidResources) })
        form.pickedDeliveryMethod = method
    }

    fun updateLocalShippingAddress(address: UserAddress?) {
        val lastAddressId = pickedShippingAddress?.id
        pickedShippingAddress = address

        if (address != null && lastAddressId != address.id) {
            compositeDisposable +=
                    storesManager.getStoreOrError().flatMap { storeRepository.storeTimeSlots(it.id) }
                            .subscribeOn(ItmSchedulers.io())
                            .subscribe({ newCheckoutMethods ->
                                           checkoutMethods = newCheckoutMethods
                                       },
                                       Timber::e)
        }
    }

    //TODO: Test
    fun updateLocalShippingInstructions(instructions: String?) {
        shippingInstructions = instructions
    }

    //TODO: Test
    fun updateLocalShippingInstructionsSwitch(isOn: Boolean) {
        shippingInstructionsSwitch = isOn
    }

    fun paymentSummary(): UiPaymentSummary {
        return UiPaymentSummary(paymentOptions = form.pickedDeliveryMethod!!.paymentsList.map { it.toUiPaymentOption(androidResources) })
    }

    fun orderSummary(locale: Locale = Locale.getDefault()): Maybe<UiOrderSummary> = orderRecapWithCartItemSnap?.let { recap ->
        storesManager.getStoreOrError().map { store ->
            UiOrderSummary(orderNumber = androidResources.getString(R.string.order_recap_number, recap.orderId),
                           totalPayableLabel = PriceFormatter.format(locale, currency, totalPayable),
                           cartItemCountLabel = shoppingCartSummary.toItemCountLabel(androidResources),
                           slotLabel = form.pickedSlot!!.toLabel(locale),
                           accessModeLabel = form.pickedSlot!!.method.toLabel(androidResources),
                           accesModeImageRes = form.pickedSlot!!.method.toImageRes(),
                           storeLabel = store.tradeNameLabel,
                           storeAddressLabel = store.fullAddress,
                           paymentOptionLabel = form.paymentMethod!!.label,
                           store = store,
                    // TAG NEEDS
                           cartItemCount = shoppingCartSummary.itemCount,
                           totalFees = fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value },
                           totalPayable = totalPayable,
                           orderRecapWithCartItemSnap = recap,
                           orderPlacement = form.toOrderPlacement(store.id))
        }.toMaybe()
    } ?: Maybe.empty<UiOrderSummary>()

    fun deleteCumbersomeProducts() {
        if (cumbersomeProducts.isNotEmpty()) shoppingCart.delete(cumbersomeProducts.map { it.product }, true)
    }

    fun cartFooter(locale: Locale = Locale.getDefault()): UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)

    //================================================
    // Validation
    //================================================
    fun validateDeliveryMethod(): Either<Boolean, Int> {
        val isAddressOk = pickedShippingAddress != null
        val accessMode = form.pickedDeliveryMethod?.accessMode
        return if (accessMode == AccessMode.SHIPPING) {
            if (isAddressOk) {
                return Either.OK
            } else {
                Either(false, R.string.delivery_fragment_validation_err_address)
            }
        } else Either.OK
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

    //TODO: Test
    val needsShippingAddressUpdate: Boolean
        get() = shippingInstructionsSwitch && pickedShippingAddress?.addressInfo?.adviceForDeliveryMan != shippingInstructions

    //================================================
    // Form
    //================================================

    class CheckoutFormModel(var orderPhoneNumber: String?, val country: Account.Country) {
        var orderPhoneOptin: Boolean? = null
        var paymentMethod: UiPaymentOption? = null
        var paymentCard: PaymentCard? = null
        var pickedSlot: TimeSlotInfo? = null
        var pickedDeliveryMethod: DeliveryMethod? = null
        var useCoupons: Boolean = false
    }

    private fun CheckoutFormModel.toOrderPlacement(driveStoreId: String) = OrderPlacement(
            storeId = driveStoreId,
            slotId = pickedSlot!!.timeSlot.id,
            smsInfos = OrderPlacement.SmsInfos(orderPhoneOptin?.let { it } ?: false, orderPhoneNumber),
            deliveryMethod = pickedDeliveryMethod!!.deliveryType,
            paymentType = paymentMethod!!.value.type,
            usingLoyalty = cashbackAmount,
            discountCode = currentBenefitCode?.code,
            paymentCard = paymentCard,
            useCoupons = useCoupons)

    //TODO: Test
    private fun computeReductions() = cashbackAmount + (currentBenefitCode?.reductionAmount() ?: .0)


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
                          val paymentOptionLabel: String,
                          val store: Store,
        //Tag Infos
                          val cartItemCount: Int,
                          val totalFees: Double,
                          val totalPayable: Double,
                          val orderRecapWithCartItemSnap: OrderRecapWithCartItemSnap,
                          val orderPlacement: OrderPlacement)
