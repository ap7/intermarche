package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.OrderPurchaseTag
import com.intermarche.moninter.analytics.OrderTag
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART_GAME
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.data.order.PlaceOrderService
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.UpsertShippingAddressInteractor
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery
import com.intermarche.moninter.domain.checkout.*
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.domain.coupon.CouponRepository
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.loyalty.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.loyalty.MaxVolumeExceededException
import com.intermarche.moninter.domain.loyalty.MaxVolumeExceededException.Companion.MAX_VOLUME_TEXT_KEY
import com.intermarche.moninter.domain.loyalty.OrderException
import com.intermarche.moninter.domain.loyalty.UnavailableProductException
import com.intermarche.moninter.domain.loyalty.UnavailableTimeSlotException
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.shopAnimations.GetOrderRecapAnimationsInteractor
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.domain.store.delivery.toSortedList
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.cart.BaseShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartBenefitsViewModel
import com.intermarche.moninter.ui.cart.view.generateGlobalBenefitsList
import com.intermarche.moninter.ui.checkout.payment.PaymentDetailsViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter.formatSlotTag
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.getErrorTextValues
import com.intermarche.moninter.utils.android.toHtmlSpanned
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.functions.BiFunction
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package as MkpDeliveryPackage

@Deprecated("Since 2021-01 : use or create domains usecases instead.")
class CheckoutViewModel(val checkoutInfosRepository: CheckoutInfosRepository,
                        var checkoutMethods: DeliveryMethods?,
                        val packages: Map<SynchronizedItems.CartSeller, List<MkpDeliveryPackage>>?,
                        private val couponRepository: CouponRepository,
                        private val upsertShippingAddressInteractor: UpsertShippingAddressInteractor,
                        private val storeRepository: StoreRepository,
                        var shoppingCartSummary: ShoppingCartSummary,
                        shoppingCart: ShoppingCart,
                        private val placeOrderService: PlaceOrderService,
                        private val orderAnimationsInteractor: GetOrderRecapAnimationsInteractor,
                        private val userProfile: UserProfile,
                        val storesManager: UserStoresManager,
                        private val androidResources: AndroidResources,
                        userSession: UserSession,
                        country: Account.Country,
                        private val usualProductsRepository: ProductSearchRepository,
                        getDeliveriesUseCase: GetDeliveriesUseCase,
                        val onlinePreferences: OnlinePreferences,
                        tagContext: TagContext,
                        val tagManager: TagManager,
                        val adsFactory: AdsFactory) : BaseShoppingCartViewModel(shoppingCart, locale = Locale.FRANCE, userStoresManager = storesManager, userSession = userSession, tagContext = tagContext, deliveriesUseCase = getDeliveriesUseCase) {

    val form = CheckoutFormModel(orderPhoneNumber = userProfile.getAccount()!!.cellPhone,
                                 country = country)

    /**
     * Need to be a calculated val because [checkoutMethods]
     * can change after delivery address change
     */
    var sortedDeliveryMethodList: List<DeliveryMethod>? = checkoutMethods?.toSortedList()


    var productCount: Int = shoppingCartSummary.itemCount

    var cumbersomeProducts = shoppingCart.getItems(ITM).extractCumbersome()

    val cartAmount: Double
        get() = if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            shoppingCart.getSnapShotCartTotalPrice()
        } else {
            shoppingCartSummary.price
        }

    var cashbackAmount: Double = 0.0

    var currentBenefitCode: PaymentBenefit? = null

    fun totalPayableLabel(locale: Locale = Locale.getDefault()) = PriceFormatter.format(locale = locale, currency = currency, price = totalPayable)

    val isSingleMode = sortedDeliveryMethodList?.size == 1

    var fees: List<Fee> = listOf()
        set(value) {
            field = value
            computeTotalPayable()
        }

    val totalPayableObservable = MutableLiveData<Double>()

    init {
        computeTotalPayable()
    }

    val totalPayable: Double get() = totalPayableObservable.value ?: 0.0
    private fun computeTotalPayable() {
        var total = cartAmount
        if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            total += form.pickedPackages.values.flatten().sumByDouble {
                it.pickedShippingType?.price ?: 0.0
            }
        }
        total += fees.sumByDouble { if (it.amount.isFree) .0 else it.amount.value }
        total -= computeReductions()
        totalPayableObservable.value = total
    }


    var orderRecap: OrderRecap? = null // The cart and total price is a snap we get locally and not from the WS.

    var orderPaymentRedirection: OrderPaymentRedirection? = null

    val hasMkpDeliveries get() = !packages.isNullOrEmpty() && shoppingCart.countUniqueMkp > 0

    fun setCartSellerPickedPackage(cartSeller: CartSeller, pickedPackageRequest: List<Delivery.Package>) {
        form.pickedPackages.put(cartSeller, pickedPackageRequest)
        computeTotalPayable()
    }

    fun clearCartSellerPickedPackage(cartSeller: CartSeller) {
        form.pickedPackages.remove(cartSeller)
        computeTotalPayable()
    }

    fun dropCartSellerPickedPackages() {
        form.pickedPackages.clear()
        computeTotalPayable()
    }

    fun getCartSellerPickedPackages(cartSeller: CartSeller): List<Delivery.Package> {
        return form.pickedPackages.get(cartSeller) ?: emptyList()
    }

    fun isPackageAlreadyPicked(pack:Delivery.Package): Boolean {
       return form.pickedPackages.values.flatten().any { it.id==pack.id && it.pickedShippingType==pack.pickedShippingType  }
    }


    fun isItmCartPresent(): Boolean {
        return if (FeatureFlippingConfig.isMarketplacev2Enabled()) shoppingCart.isItmSellerPresent() else true
    }


    fun getUiBenefit(context: Context): ShoppingCartBenefitsViewModel {
        return shoppingCartSummary.uiCartBenefits?.let {
            benefitUiVisibility.set(true)
            val globalBenefitsList = generateGlobalBenefitsList(it, context)
            ShoppingCartBenefitsViewModel(globalBenefitsList)
        } ?: kotlin.run {
            benefitUiVisibility.set(false)
            return ShoppingCartBenefitsViewModel(emptyList())
        }
    }

    val totalDiscountCartBenefit: Double = if (FeatureFlippingConfig.isMarketplacev2Enabled()) shoppingCart.lastValorisationForCartsV2.value?.values?.sumByDouble {
        it.totalDiscount ?: 0.0
    } ?: 0.0 else uiCartBenefits?.totalDiscountSource ?: 0.0

    var benefitUiVisibility = ObservableBoolean(false)

    var orderTag: OrderTag? = null
    var orderPurchaseTag: OrderPurchaseTag? = null
    var pickedShippingAddress: UserAddress? = null

    var shippingInstructions: String? = null

    var shippingInstructionsSwitch: Boolean = false
    var prepareConfirmationSwitch: Boolean = true

    val useCashback: Boolean
        get() = cashbackAmount > 0

    var totalOrderPaid: Double = shoppingCartSummary.price

    var paymentDetailsViewModel: PaymentDetailsViewModel? = null

    var deliveryServiceProviderPicked: Pair<ServiceProvider, ServiceProviderMetaData?>? = null

    var blockRefreshTimeSlot = true

    var onOrderPlaced: (String) -> Unit = {
        tagManager.sendOrderConfirmation(orderId = it,
                                         totalPrice = paymentDetailsViewModel?.totalPriceWithoutLoyalty
                                                 ?: cartAmount
        )
    }

    var loyaltyBenefitExpirationDate = shoppingCart.getItems().mapNotNull { item ->
        item.product.benefits.filter { it is LoyaltyCardBenefit }
                .map { (it as LoyaltyCardBenefit).expirationDate as ZonedDateTime }.min()
    }.min()//TODO Test unitaire CF PR 694

    fun closedRayonsItemList(listEan: List<String>): List<Item> {
        return if (listEan.isEmpty()) {
            emptyList()
        } else {
            shoppingCart.getItems()
                    .filter {
                        it.product.idProduit in listEan
                    }
        }
    }

    fun loyaltyBenefitExpirationItemList(timeSlotStart: ZonedDateTime) = shoppingCart.getItems().filter {
        it.product.benefits.any { benefit -> benefit is LoyaltyCardBenefit && benefit.expirationDate?.isBefore(timeSlotStart) ?: false }
    }

    fun loyaltyBenefitAmountExpired(timeSlot: ZonedDateTime) =
            loyaltyBenefitExpirationItemList(timeSlot).sumByDouble { (it.product.benefits.first { it is LoyaltyCardBenefit } as LoyaltyCardBenefit).amount * it.quantityIncrementCount }

    fun hasLoyaltyCard() = userProfile.hasLoyaltyCard()

    //================================================
    // Operations
    //================================================


    fun observeDriveStore(): Single<Store> = storesManager.getStoreOrError()

    fun observePlacingOrder(): Completable {
        val idJackPotAccepted = onlinePreferences.getAnimationAcceptedId()
        return storesManager.getStoreOrError()
                .flatMap {
                    placeOrderService.placeOrder(form.toOrderPlacement(it.id, idJackPotAccepted, serviceProvider = deliveryServiceProviderPicked?.first), onOrderPlaced)

                }.map {
                    orderRecap = it
                    orderTag = OrderTag(orderId = it.orderId,
                                        orderShipping = getShippingFees(),
                                        shoppingCartItems = it.cartItemsSnap,
                                        orderTotal = paymentDetailsViewModel?.totalPriceWithoutLoyalty,
                                        orderCoupon = paymentDetailsViewModel?.couponDiscount
                    )
                    buildOrderPurchaseTag(it.orderId, false)

                    onlinePreferences.removeConsentAnimation()
                }
                .onErrorResumeNext {
                    Single.error(mapOrderError(it))
                }
                .toCompletable()
    }

    private fun mapOrderError(throwable: Throwable): Throwable {
        return when (throwable) {
            is ShoppingCartConflictFoundException -> {
                return throwable.synchronizedItems.conflict?.maxVolumeExceeded?.let {
                    MaxVolumeExceededException(throwable, it.toString())
                } ?: UnavailableProductException(throwable)
            }

            is BadRequestException -> {
                val errorObject = Gson().fromJson(throwable.errorBody, ErrorJson::class.java).errors?.firstOrNull()
                return if (errorObject != null) {
                    if (FeatureFlippingConfig.isUnavailableSlotsEnabled() && UnavailableTimeSlotException.isUnavailableTimeSlotException(errorObject.code)) {
                        UnavailableTimeSlotException(errorObject.code, throwable)
                    } else if (LoyaltyBalanceExceededException.isLoyaltyBalanceExceededException(errorObject.code)) {
                        LoyaltyBalanceExceededException(throwable)
                    } else if (FeatureFlippingConfig.is60lErrorManagementEnabled() && MaxVolumeExceededException.isMaxVolumeExceededException(errorObject.code)) {
                        val errorTextValues = errorObject.message?.getErrorTextValues()
                        errorTextValues?.get(MAX_VOLUME_TEXT_KEY)?.let {
                            MaxVolumeExceededException(throwable = throwable, maxVolume = it)
                        } ?: OrderException(throwable)
                    } else {
                        OrderException(throwable)
                    }
                } else {
                    OrderException(throwable)

                }
            }
            else -> {
                OrderException(throwable)
            }
        }
    }

    private fun getShippingFees(): Double {
        return fees.filter {
            it.type == DELIVERY || it.type == PREPARATION
        }.sumByDouble { it.amount.value }
    }

    fun observePlacingOrderWithPayment(): Completable {
        val idJackPotAccepted = onlinePreferences.getAnimationAcceptedId()
        return storesManager.getStoreOrError()
                .flatMap {
                    placeOrderService.placeOrderWithPayment(form.toOrderPlacement(it.id, idJackPotAccepted, deliveryServiceProviderPicked?.first), FeatureFlippingConfig.isPaylineEnabled())
                }
                .onErrorResumeNext {
                    Single.error(mapOrderError(it))
                }
                .doOnSuccess {
                    orderPaymentRedirection = it
                    orderTag = OrderTag(
                            orderShipping = getShippingFees(),
                            shoppingCartItems = it.cartItemsSnap,
                            orderTotal = paymentDetailsViewModel?.totalPriceWithoutLoyalty,
                            orderCoupon = paymentDetailsViewModel?.couponDiscount
                    )
                    buildOrderPurchaseTag(null, true)
                }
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

    private fun buildOrderPurchaseTag(orderId: String?, isWithPayment: Boolean) {
        orderPurchaseTag = OrderPurchaseTag(
                orderId = orderId,
                orderTotalValue = paymentDetailsViewModel?.totalPriceWithoutLoyalty,
                orderCouponValue = paymentDetailsViewModel?.couponValue ?: 0.0,
                orderVoucherCodeValue = paymentDetailsViewModel?.discountValue ?: 0.0,
                orderPreparationFee = fees.firstOrNull { fee -> fee.type == PREPARATION }?.amount?.value,
                orderDeliveryValue = fees.firstOrNull { fee -> fee.type == DELIVERY }?.amount?.value
                        ?: 0.0,
                orderDeliveryExtraCost = fees.filter { fee -> fee.type == DELIVERY || fee.type == VOLUME }.map { fee -> fee.amount.value }.sum(),
                orderRefundValue = paymentDetailsViewModel?.cashbackValue,
                orderPaymentOption = if (isWithPayment) "CB" else "borne",
                orderSlotTime = form.pickedSlot?.startTime?.let {
                    formatSlotTag(it)
                },
                orderServiceType = form.pickedDeliveryMethod?.accessMode?.value,
                orderProductQuantity = shoppingCart.getItems().size,
                orderItemQuantity = shoppingCart.getItems(ITM).sumBy { item -> item.quantityIncrementCount },
                pickedDeliveryPartner = deliveryServiceProviderPicked?.second?.label
        )
    }

    //================================================
    // Form update
    //================================================

    /**
     * Prepare data for the CheckoutRecapActivity
     */
    fun updateFromCheckoutInfosRepository() {
        val data = checkoutInfosRepository.checkoutData

        // DeliveryMethods could have changed, reset accordingly.
        checkoutMethods = data.deliveries.itmDeliveryMethods
        shoppingCartSummary = getCartSummary(ITM)
        reinitValues()
        tagContext.updateStoreDeliveryPartners(getDeliveryServicesProvidersMetaDatas())

        // Update user choices.
        val selectedMethod = data.deliveries.itmDeliveryMethods?.deliveryMethods?.get(data.chosenAccessMode)
        val selectedSlot = selectedMethod?.daysList?.flatMap { it.timeSlots }
                ?.find { it.id == data.chosenSlotId }
        if (selectedMethod != null && selectedSlot != null) {
            updateSlot(selectedMethod, selectedSlot)
        }

        if (data.chosenDeliveryProviderId != null) {
            setDeliveryServiceProviderPicked(data.chosenDeliveryProviderId)
        }

        form.needBag = data.needBag

        // Payment
        form.paymentMethod = data.getMethod()?.paymentsList?.firstOrNull { it.type == data.paymentType }?.toUiPaymentOption(androidResources)
        form.paymentCard = data.paymentCard
    }

    /**
     * Put data set in CheckoutRecapActivity in repository.
     */
    fun updateToCheckoutInfosRepository() {
        val data = checkoutInfosRepository.checkoutData

        data.pickedShippingAddress = pickedShippingAddress

        data.isDeliveryInstructionsOn = shippingInstructionsSwitch
        data.deliveryInstructions = shippingInstructions

        data.prepareConfirmationSms = form.orderPhoneOptin?: false
        data.phoneNumber = form.orderPhoneNumber

        checkoutInfosRepository.updateData(data)
    }

    fun updateSlot(method: DeliveryMethod, timeSlot: DeliveryMethod.TimeSlot) {
        form.pickedDeliveryMethod = method
        if (timeSlot.serviceProviders.size == 1) {
            deliveryServiceProviderPicked = Pair(timeSlot.serviceProviders[0], method.serviceProvidersMetaData?.firstOrNull { it.idServiceProvider == timeSlot.serviceProviders[0].id })
            fees = method.getFees(timeSlot, timeSlot.serviceProviders[0])
        } else fees = method.getFees(timeSlot)
        form.pickedSlot = TimeSlotInfo(method.accessMode, timeSlot, fees.map { it.toUiFee(androidResources) })
    }

    fun updateLocalShippingAddress(address: UserAddress?) {
        val lastAddressId = pickedShippingAddress?.id
        pickedShippingAddress = address
        if (address != null && lastAddressId != address.id && !blockRefreshTimeSlot) {
            blockRefreshTimeSlot = false
            compositeDisposable +=
                    storesManager.getStoreOrError().flatMap { storeRepository.storeTimeSlots(it.id) }
                            .subscribeOn(ItmSchedulers.io())
                            .subscribe({ newCheckoutMethods ->
                                           checkoutMethods = newCheckoutMethods
                                           val deliveryPartners = getDeliveryServicesProvidersMetaDatas()
                                           tagContext.updateStoreDeliveryPartners(deliveryPartners)
                                           reinitValues()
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

    fun orderSummary(onAnimationClick: (url: String) -> Unit, locale: Locale = Locale.getDefault()): Maybe<UiOrderSummary> = orderRecap?.let { recap ->
        Single.zip(storesManager.getStoreOrError(), orderAnimationsInteractor.execute(recap.orderId), BiFunction<Store, List<ShopAnimation>, UiOrderSummary> { store, animations ->
            if (orderTag?.orderId == null) orderTag?.orderId = recap.orderId
            if (orderPurchaseTag?.orderId == null) orderPurchaseTag?.orderId = recap.orderId
            UiOrderSummary(orderNumber = androidResources.getString(R.string.order_recap_number, recap.orderId),
                           totalPayableLabel = androidResources.getString(string.order_recap_total_commande, PriceFormatter.format(locale, currency, paymentDetailsViewModel?.totalPriceWithoutLoyalty
                                   ?: 0.0)),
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
                           orderRecap = recap,
                           orderPlacement = form.toOrderPlacement(store.id, null, deliveryServiceProviderPicked?.first),
                           shopAnimations = animations.toShopAnimationsViewModel(onAnimationClick))
        }).toMaybe()
    } ?: Maybe.empty<UiOrderSummary>()

    fun deleteCumbersomeProducts() {
        if (cumbersomeProducts.isNotEmpty()) shoppingCart.delete(cumbersomeProducts)
    }

    fun cartFooter(locale: Locale = Locale.getDefault()): UiCartFooter = shoppingCartSummary.toUiShoppingCartSummary(androidResources, locale)

    fun updateNeedBag(newValue: Boolean?) {
        form.needBag = newValue
    }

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

    fun checkMaxAllowedOrderReached(): Pair<Boolean, String?> {
        return form.paymentMethod?.maxOrderAllowed?.let {
            Pair(cartAmount > it, PriceFormatter.format(Locale.FRANCE, currency, it))
        } ?: Pair(false, null)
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
        var needBag: Boolean? = null
        val pickedPackages: MutableMap<CartSeller, List<Delivery.Package>> = mutableMapOf()
    }

    private fun CheckoutFormModel.toOrderPlacement(driveStoreId: String, idJackPotAccepted: List<Int>?, serviceProvider: ServiceProvider?) = OrderPlacement(
            storeId = driveStoreId,
            slotId = pickedSlot!!.timeSlot.id,
            smsInfos = OrderPlacement.SmsInfos(orderPhoneOptin?.let { it }
                                                       ?: false, orderPhoneNumber),
            deliveryMethod = pickedDeliveryMethod!!.deliveryType,
            paymentType = paymentMethod!!.value.type,
            usingLoyalty = cashbackAmount,
            discountCode = currentBenefitCode?.code,
            paymentCard = paymentCard,
            idJackpotAccepted = idJackPotAccepted,
            useCoupons = useCoupons,
            serviceProvider = serviceProvider,
            needBag = needBag)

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

    fun observeMkpItems(): Observable<Collection<Item>> {
        val items = shoppingCart.getItems(cartType = MKP)
        return Observable.just(items)
    }

    fun orderWasPaid(): Completable = placeOrderService.orderWasPaid()
            .onErrorComplete()
            .doOnComplete {
                onlinePreferences.removeConsentAnimation()
            }

    fun reinitValues() {
        sortedDeliveryMethodList = checkoutMethods?.toSortedList()
        productCount = shoppingCartSummary.itemCount
        computeTotalPayable()
    }

    fun saveStartTime() {
        userProfile.saveTimeStartTunnel(System.currentTimeMillis())
    }

    fun didUserSpendAnHourInTunnel(): Boolean {
        val now = System.currentTimeMillis()
        val startTime = userProfile.getTimeStartTunnel()
        val diffInHours = (now - startTime) / (60 * 60 * 1000)
        return diffInHours >= 1
    }

    fun inValidateCacheAfterOrder() {
        userProfile.getAuthProfile()?.accountId?.let {
            storesManager.getStoreSafe()
                    .toObservable()
                    .flatMap { store ->
                        return@flatMap usualProductsRepository.invalidateCacheUsualProducts(accountId = it, store = store)
                    }
                    .subscribe({
                                   Timber.e("Entry removed")
                               },
                               {
                                   CrashlyticsExceptionReporter.reportNotFatalException(it, "${CheckoutViewModel::class.java.simpleName}inValidateCacheAfterOrder")
                                   Timber.e(it.toString())
                               })

        }
    }

    fun getDeliveryServicesProvidersMetaDatas(): List<ServiceProviderMetaData> {
        return checkoutMethods?.deliveryMethods?.let {
            it[SHIPPING]?.serviceProvidersMetaData ?: emptyList()
        } ?: emptyList()
    }

    fun getDeliveryServiceProvidersOfSlotPicked(): List<ServiceProvider> {
        return form.pickedSlot?.timeSlot?.serviceProviders ?: emptyList()
    }

    fun setDeliveryServiceProviderPicked(id: String?) {
        id?.let {
            checkoutMethods?.deliveryMethods?.let { deliveryMethods ->
                val serviceProvider = form.pickedSlot?.timeSlot?.serviceProviders?.firstOrNull { t -> t.id == id }
                val serviceProviderMetaData = deliveryMethods[SHIPPING]?.serviceProvidersMetaData?.firstOrNull { t -> t.idServiceProvider == id }
                if (serviceProvider != null && serviceProviderMetaData != null) {
                    deliveryServiceProviderPicked = Pair(serviceProvider, serviceProviderMetaData)
                    form.pickedSlot?.timeSlot?.let { slot ->
                        fees = form.pickedDeliveryMethod?.getFees(slot, serviceProvider) ?: listOf()
                    }
                    form.pickedSlot?.fees = fees.map { it.toUiFee(androidResources) }
                }
            }

        }
    }

    fun getShippingExtraCostViewModel(): ShippingExtraCostViewModel? {
        val deliveryMethod = (checkoutMethods?.deliveryMethods)?.get(SHIPPING) ?: return null
        return ShippingExtraCostViewModel(deliveryMethod)
    }

    fun getVolumeFeeAmount(): Amount? {
        return fees.firstOrNull { it.type == VOLUME }?.amount
    }

    fun getLocationFeeAmount(): Amount? {
        return fees.firstOrNull { it.type == LOCATION }?.amount
    }

    fun getLuckyCartGame(): Single<Banner> {
        orderRecap?.orderId?.let { orderId ->
            return adsFactory.loadBanner(LUCKY_CART_GAME, Bundle().apply {
                putString(AdsFactory.LUCKY_GAME_ORDER_ID, orderId)
            })
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
        }

        return Single.error(Exception("Order id not available."))
    }

}

interface DeliveryMethodAvailabilityStatus {
    fun isEmptyView(): Boolean
    fun getMessage(context: Context?): String? = null
    fun getDescription(context: Context?): String? = null
}

class DeliveryMethodAvailable : DeliveryMethodAvailabilityStatus {
    override fun isEmptyView(): Boolean {
        return false
    }
}


class MinAmountNotReached(val minAmount: String?) : DeliveryMethodAvailabilityStatus {
    override fun isEmptyView() = true


    override fun getMessage(context: Context?): String? {
        return context?.getString(R.string.delivery_empty_state_title, minAmount)
    }

    override fun getDescription(context: Context?): String? {
        return context?.getString(R.string.delivery_empty_state_msg)
    }
}

class OnlineMaximumOrderAmountReached(val maxOrderAmount: String?) : DeliveryMethodAvailabilityStatus {
    override fun isEmptyView() = true

    override fun getMessage(context: Context?): String? {
        return context?.getString(R.string.shopping_cart_validation_warning_max_dialog_msg, maxOrderAmount)

    }

}


fun PaymentBenefit.reductionAmount() = if (isImmediate) (this as BenefitCode.DiscountBenefit).discountAmount else .0

internal fun DeliveryMethod.isAvailable(amountCart: Double): DeliveryMethodAvailabilityStatus {
    return if (paymentsList.size == 1 && FeatureFlippingConfig.isMaxPaymentReachedEnabled()) {
        val paymentOption = paymentsList[0]
        if (paymentOption.type == ONLINE && paymentOption.isBlockingOrderAmount && paymentOption.maxOrderAmount < amountCart) {
            OnlineMaximumOrderAmountReached(maxOrderAmount = PriceFormatter.format(Locale.FRANCE, currency, paymentOption.maxOrderAmount))
        } else {
            if (isAboveMinimumOrder(amountCart)) DeliveryMethodAvailable() else MinAmountNotReached(minAmount = PriceFormatter.format(Locale.FRANCE, currency, this.minAmount))
        }
    } else {
        if (isAboveMinimumOrder(amountCart)) DeliveryMethodAvailable() else MinAmountNotReached(minAmount = PriceFormatter.format(Locale.FRANCE, currency, this.minAmount))
    }
}

internal fun DeliveryMethod.isAboveMinimumOrder(amountCart: Double): Boolean = minAmount <= amountCart
fun Collection<Item>.extractCumbersome(): List<Item> {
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
                          val storeAddressLabel: String?,
                          val paymentOptionLabel: String,
                          val store: Store,
        //Tag Infos
                          val cartItemCount: Int,
                          val totalFees: Double,
                          val totalPayable: Double,
                          val orderRecap: OrderRecap,
                          val orderPlacement: OrderPlacement,
                          val shopAnimations: CheckoutShopAnimationsViewModel?)

data class CheckoutShopAnimationsViewModel(val animationViewModels: List<CheckoutShopAnimationViewModel>)

data class CheckoutShopAnimationViewModel(val title: String,
                                          val text: String,
                                          val footer: String?,
                                          val actionName: String,
                                          val imageUrl: String?,
                                          val action: () -> Unit,
                                          override val layout: Int = R.layout.order_recap_shop_animation_item,
                                          override val variable: Int = BR.model) : AutobindedViewModel {

    val formattedText = text.toHtmlSpanned()
}

private fun List<ShopAnimation>.toShopAnimationsViewModel(onAnimationClick: (url: String) -> Unit) = CheckoutShopAnimationsViewModel(this.map { it.toShopAnimationViewModel(onAnimationClick) })

private fun ShopAnimation.toShopAnimationViewModel(onAnimationClick: (url: String) -> Unit): CheckoutShopAnimationViewModel {

    val action = actions.firstOrNull() { it.type == URL }
    return CheckoutShopAnimationViewModel(title = title,
                                          text = text,
                                          footer = footerText,
                                          actionName = action?.text ?: "",
                                          imageUrl = images.firstOrNull { it.type == FOREGROUND }?.url,
                                          action = {
                                              if (action != null) {
                                                  onAnimationClick(action.value)
                                              }
                                          })
}


