package com.intermarche.moninter.ui.checkout.payment

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetCheckoutStockChangedUseCase
import com.intermarche.moninter.domain.checkout.GetOrderValidationUseCase
import com.intermarche.moninter.domain.checkout.OnlineOrderResponse
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.SmsInfos
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException
import com.intermarche.moninter.domain.checkout.ValidationErrorCode
import com.intermarche.moninter.domain.checkout.ValidationExceptionalPaymentRecommended
import com.intermarche.moninter.domain.checkout.ValidationOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.checkout.validateExceptionToSupportCode
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxItemsNumberExceededException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.OrderBadRequestException
import com.intermarche.moninter.domain.order.OrderErrorCode
import com.intermarche.moninter.domain.order.OrderExceptionalPaymentRecommended
import com.intermarche.moninter.domain.order.OrderOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.StockChangedProductsCheckout
import com.intermarche.moninter.domain.order.UnavailableProductException
import com.intermarche.moninter.domain.order.orderExceptionToSupportCode
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.checkout.orderrecap.OrderRecapAddressesViewHolder
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity.Companion.PAYLINE_TOKEN_PARAMETER_NAME
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.shared.entities.DialogUIState
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.toLiveData
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.security.InvalidParameterException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

@Suppress("LongParameterList")
class PaymentViewModel(
    private val userProfile: UserProfile,
    private val itmReductionsUseCase: UseItmReductionsUseCase,
    private val paymentMethodUseCase: PaymentMethodUseCase,
    val totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val paymentUseCase: PaymentUseCase,
    private val getOrderValidationUseCase: GetOrderValidationUseCase,
    private val resources: AndroidResources,
    val formValidator: FormValidator = FormValidator(),
    private val getCheckoutStockChangedUseCase: GetCheckoutStockChangedUseCase,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val shoppingCartSummary: ShoppingCartSummary,
    private val recapUseCase: RecapUseCase,
    val orderRecapUseCase: OrderRecapUseCase,
    private val shoppingCart: ShoppingCart,
    private val incidentsUseCase: IncidentsUseCase
) : ViewModel(), LifecycleObserver {
    data class PaymentUIState(
        val error: DialogUIState? = null,
        val isOnlineErrorWarningVisible: Boolean = false,
        val errorPaymentFallback: DialogUIState? = null,
        val errorStockChangedItems: List<ShoppingCart.Item>? = null
    )

    sealed class SingleEvent {
        data class OpenUrl(val url: String) : SingleEvent()
        data class GotoEditBillingAddress(val address: BillingAddress) : SingleEvent()
        object GotoOrderRecap : SingleEvent()
        data class GotoPaylineWebview(
            val url: String,
            val isCashbackUsed: Boolean,
            val isRetry: Boolean
        ) : SingleEvent()

        data class GotoPayboxWebview(val url: String, val isCashbackUsed: Boolean) : SingleEvent()

        object BackToCart : SingleEvent()
        object BackToDeliveries : SingleEvent()
        object BackToHome : SingleEvent()

        object TagPlaceOrder : SingleEvent()
        data class TagOrderSuccess(
            val itmOrderId: String,
            val totalPrice: Double,
            val orderData: OrderData?,
            val itmOrderValue: Double,
            val orderType: String,
            val orderId: String,
            val cartItmItems: List<ShoppingCart.Item>
        ) : SingleEvent()

        object TagOrderFailedTimeout : SingleEvent()
    }

    private val _state = MutableStateFlow(PaymentUIState())
    val state: StateFlow<PaymentUIState> = _state

    private fun showError(error: DialogUIState) {
        _state.update { it.copy(error = error) }
    }

    val singleEvent = LiveEvent<SingleEvent>()

    val addressesViewModel = ObservableField<OrderRecapAddressesViewHolder>()

    val hasItmDeliveries = paymentMethodUseCase.hasItmDeliveries
    val isItmReductionsVisible = itmReductionsUseCase.enableItmReductions

    val cashback = if (isItmReductionsVisible) CashbackViewModel(itmReductionsUseCase) else null
    val isCashbackVisible = isItmReductionsVisible && cashback?.isShown == true

    val discount =
        if (isItmReductionsVisible) DiscountViewModel(itmReductionsUseCase, resources) else null

    val termsOfService = TermsOfServiceViewModel(
        this,
        userProfile,
        chooseDeliveryUseCase.hasItmDeliveries,
        chooseDeliveryUseCase.hasMkpDeliveries
    ) { url ->
        singleEvent.pushEvent(
            SingleEvent.OpenUrl(url)
        )
    }

    val coupons = ObservableField<PaymentVouchersViewModel>()
    val isCouponsVisible = ObservableBoolean(false)

    val paymentMethodViewModel = PaymentMethodViewModel(
        parentViewModel = this,
        paymentMethodUseCase = paymentMethodUseCase
    )

    val itmCartHeaderViewModel = if (hasItmDeliveries) {
        CartHeaderViewModel(
            sellerId = ITM_SELLER_ID,
            sellerName = ITM_SELLER_NAME,
            cartsCount = totalCommandUseCase.sellerCount,
            cartNumber = 1,
            productCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
            price = totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
            clearCart = null
        )
    } else null

    val itmPaymentDeliveryFeesViewModel = if (hasItmDeliveries) {
        PaymentDeliveryFeesViewModel(
            chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(),
            chooseDeliveryUseCase.getSelectedMethod()?.let { ShippingExtraCostViewModel(it) },
            paymentMethodUseCase.itmFees
        )
    } else null

    val scrollToChild = ObservableInt(-1)

    val mkpItems = buildPackagesItems()

    val discountAmount get() = itmReductionsUseCase.discountAmount
    val vouchersAmount get() = itmReductionsUseCase.vouchersAmount
    val cashbackAmount get() = itmReductionsUseCase.cashbackAmount

    val isLoading = MutableLiveData<Boolean>(false)

    var footerViewModel = CartFooterViewModel(
        price = totalCommandUseCase.totalPayable.toLiveData(),
        count = MutableLiveData(totalCommandUseCase.count),
        savings = MutableLiveData(totalCommandUseCase.savings),
        nextTextId = MutableLiveData(R.string.payment_cta_legacy),
        isValid = MutableLiveData(true),
        isLoading = isLoading,
        clickAction = ::order
    )

    var paymentRedirectionUrl: String? = null
        private set

    var isOnlinePaymentRequested: Boolean
        get() = paymentRedirectionUrl != null
        private set(value) {
            if (!value) paymentRedirectionUrl = null
        }

    // Expose these three data for tag sendPaymentView
    val sendPaymentViewTagBundle: Triple<AccessMode, TimeSlot, Boolean>?
        get() {
            val accessMode = chooseDeliveryUseCase.getChosenAccessMode()
            val timeSlot = chooseDeliveryUseCase.getSelectedSlot()
            val orderPhoneOptin = recapUseCase.isDeliveryConfirmationOn
            return if (accessMode != null && timeSlot != null) {
                Triple(accessMode, timeSlot, orderPhoneOptin)
            } else {
                null
            }
        }

    // True when payment has been tried at least once. Next orders or validates will be retries.
    private var paymentAttemptDone: Boolean = false

    fun isCashbackUsed(): Boolean = cashbackAmount > 0.0

    // TODO : Check if we have proper feedback to user on why validation failed for the cases
    //  cashback.isValid() == false
    fun validate(): Boolean {
        // Call these separately to display error labels.
        val isTosValid = termsOfService.validateTos()
        val isPaymentMethodValid = paymentMethodViewModel.validate()
        val isFormValid = formValidator.validateForm()

        return isTosValid && isPaymentMethodValid && isFormValid &&
            (cashback == null || cashback.isValid())
    }

    fun resetCashback() {
        cashback?.reset()
    }

    fun scrollToPaymentMethod() {
        scrollToChild.set(R.id.payment_methods)
    }

    fun scrollToCashback() {
        scrollToChild.set(R.id.payment_cashback)
    }

    private fun retryPayment(paymentType: DeliveryMethod.PaymentOption.Type) {
        paymentMethodUseCase.setPayment(paymentType)
        order(isFallback = true)
    }

    private fun dismissError() {
        _state.update { it.copy(error = null) }
    }
    private fun dismissErrorRedirectTo(event: SingleEvent) {
        dismissError()
        singleEvent.pushEvent(event)
    }

    fun dismissErrorStockChanged() {
        _state.update { it.copy(errorStockChangedItems = null) }
    }

    fun order(isFallback: Boolean = false) {
        if (isLoading.value == true) {
            return
        }

        isLoading.value = true
        if (!validate()) {
            isLoading.value = false
            return
        }
        singleEvent.pushEvent(SingleEvent.TagPlaceOrder)

        val observable = if (paymentMethodUseCase.isOnlinePayment) {
            paymentUseCase.placeOrderOnline(isRetry = paymentAttemptDone)
        } else {
            paymentUseCase.placeOrderOffline(isFallback = isFallback)
        }

        compositeDisposable += observable
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doFinally { isLoading.value = false }
            .subscribe({
                if (paymentMethodUseCase.isOnlinePayment) {
                    val url = when (it) {
                        is OnlineOrderResponse -> it.url
                        else -> throw(InvalidParameterException("No redirection url"))
                    }
                    paymentRedirectionUrl = url
                    singleEvent.pushEvent(
                        if (url.contains(PAYLINE_TOKEN_PARAMETER_NAME))
                            SingleEvent.GotoPaylineWebview(
                                url,
                                isCashbackUsed(),
                                paymentAttemptDone
                            )
                        else SingleEvent.GotoPayboxWebview(url, isCashbackUsed())
                    )
                } else {
                    singleEvent.pushEvent(SingleEvent.GotoOrderRecap)
                }
                // Tags
                if (!paymentMethodUseCase.isOnlinePayment) {
                    tagOrderSuccess()
                }
            }, {
                handleOrderError(it)
                if (!paymentMethodUseCase.isOnlinePayment) {
                    tagOrderFailure(it)
                }
            })
    }

    private fun handleOrderError(throwable: Throwable?) {
        paymentAttemptDone = true
        paymentMethodViewModel.selectedPaymentType = paymentMethodUseCase.selectedPaymentType

        when (throwable) {
            is OrderExceptionalPaymentRecommended ->
                paymentMethodUseCase.exceptionalFallbackPaymentOption?.let {
                    showRetryPaymentElements(
                        throwable.traceId, throwable.errorCode.toSupportCode(), it
                    )
                } ?: handleOrderError(throwable.cause)

            is OrderOnlinePaymentNotRecommendedException ->
                paymentMethodUseCase.fallbackPaymentOption?.let {
                    showRetryPaymentElements(
                        throwable.traceId, throwable.errorCode.toSupportCode(), it
                    )
                } ?: handleOrderError(throwable.cause)

            is OrderBadRequestException -> showError(
                DialogUIState(
                    title = throwable.errorCode.toTitle(throwable),
                    message = throwable.errorCode.toMessage(),
                    primaryLabel = throwable.errorCode.toActionLabel(),
                    primaryAction = throwable.errorCode.toAction(),
                    supportCode = throwable.errorCode.toSupportCode(),
                    traceId = throwable.traceId
                )
            )

            is UnavailableProductException -> showError(
                DialogUIState(
                    title = R.string.checkout_conflict_dialog_tunel2_title,
                    message = R.string.checkout_conflict_dialog_tunel2_msg,
                    primaryLabel = R.string.checkout_conflict_dialog_tunel2_cta,
                    primaryAction = { dismissErrorRedirectTo(SingleEvent.BackToCart) },
                    supportCode = null,
                    traceId = throwable.traceId
                )
            )
            is StockChangedProductsCheckout -> _state.update {
                it.copy(
                    errorStockChangedItems = getCheckoutStockChangedUseCase
                        .execute(throwable.productsId).ifEmpty { it.errorStockChangedItems }
                )
            }

            else -> showError(
                DialogUIState(
                    title = R.string.payment_error_default_cart_title,
                    message = R.string.payment_error_default_cart_message,
                    primaryLabel = R.string.retry,
                    primaryAction = ::dismissError,
                    supportCode = orderExceptionToSupportCode(throwable),
                    traceId = (throwable as? ApiException)?.traceId
                )
            )
        }
    }

    fun handlePaymentError(throwable: Throwable?) {
        paymentAttemptDone = true
        paymentMethodViewModel.selectedPaymentType = paymentMethodUseCase.selectedPaymentType

        when (throwable) {
            is ValidationExceptionalPaymentRecommended ->
                paymentMethodUseCase.exceptionalFallbackPaymentOption?.let {
                    showRetryPaymentElements(
                        throwable.traceId, throwable.errorCode.toSupportCode(), it
                    )
                } ?: handlePaymentError(throwable.cause)

            is ValidationOnlinePaymentNotRecommendedException ->
                paymentMethodUseCase.fallbackPaymentOption?.let {
                    showRetryPaymentElements(
                        throwable.traceId, throwable.errorCode.toSupportCode(), it
                    )
                } ?: handlePaymentError(throwable.cause)

            is ValidationBadRequestException -> showError(
                DialogUIState(
                    title = throwable.errorCode.toTitle(),
                    message = throwable.errorCode.toMessage(),
                    primaryLabel = throwable.errorCode.toActionLabel(),
                    primaryAction = throwable.errorCode.toAction(),
                    supportCode = throwable.errorCode.toSupportCode(),
                    traceId = throwable.traceId
                )
            )

            else -> showError(
                DialogUIState(
                    title = R.string.payment_error_payment_refused_title,
                    message = R.string.payment_error_payment_refused_message,
                    primaryLabel = R.string.retry,
                    primaryAction = ::dismissError,
                    supportCode = validateExceptionToSupportCode(throwable),
                    traceId = (throwable as? ApiException)?.traceId
                )
            )
        }
    }

    fun handlePayboxPaymentError(status: CBPaymentStatus?) {
        paymentMethodUseCase.fallbackPaymentOption?.let {
            showRetryPaymentElements(null, null, it)
        } ?: paymentMethodUseCase.exceptionalFallbackPaymentOption?.let {
            showRetryPaymentElements(null, null, it)
        } ?: run {
            val title = when (status) {
                CBPaymentStatus.FAIL_SECURITY,
                CBPaymentStatus.FAIL ->
                    R.string.payment_error_payment_refused_check_card_title

                CBPaymentStatus.TIMEOUT ->
                    R.string.payment_error_session_expired_title

                // CBPaymentStatus.ERROR ->
                else ->
                    R.string.payment_error_payment_refused_title
            }
            val message = when (status) {
                CBPaymentStatus.FAIL_SECURITY,
                CBPaymentStatus.FAIL ->
                    R.string.payment_error_payment_refused_check_card_message

                CBPaymentStatus.TIMEOUT ->
                    R.string.payment_error_session_expired_message

                // CBPaymentStatus.ERROR ->
                else ->
                    R.string.payment_error_payment_refused_message
            }

            showError(
                DialogUIState(
                    title = title,
                    message = message,
                    primaryLabel = R.string.retry,
                    primaryAction = ::dismissError,
                    traceId = null,
                    supportCode = null
                )
            )
        }
    }

    private fun showRetryPaymentElements(
        traceId: String?,
        supportCode: String?,
        paymentOption: DeliveryMethod.PaymentOption
    ) {
        _state.update {
            it.copy(
                errorPaymentFallback = DialogUIState(
                    title = null,
                    message = if (paymentOption.isExceptional)
                        getStringI18N(
                            R.string.payment_online_error_fallback_store_msg,
                            paymentOption.methods.joinToString(", ") { it.toLabel() }
                        )
                    else R.string.payment_online_error_fallback_msg,
                    primaryLabel = R.string.payment_online_error_fallback_store_cta,
                    primaryAction = {
                        _state.update { it.copy(errorPaymentFallback = null) }
                        retryPayment(paymentOption.type)
                    },
                    secondaryLabel = R.string.payment_online_error_fallback_retry_cta,
                    secondaryAction = {
                        _state.update { it.copy(errorPaymentFallback = null) }
                        retryPayment(ONLINE)
                    },
                    traceId = traceId,
                    supportCode = supportCode
                )
            )
        }
    }

    // Paybox case.
    fun onPayboxPaymentDone(orderId: String?) {
        if (orderId == null) {
            return
        }

        val orderRecap = OrderData(
            id = orderId,
            amount = totalCommandUseCase.totalPayableValue,
            paymentType = OrderPlaced.PaymentOption.Type.ONLINE.name,
            // only one ITM order in this case.
            orders = listOf(
                OrderResponse.Order(
                    amount = totalCommandUseCase.totalPayableValue,
                    id = orderId,
                    backOfficeOrderId = orderId,
                    catalog = CatalogType.PDV,
                    deliveryType = chooseDeliveryUseCase.getChosenAccessMode(),
                    discountCodeAmount = discountAmount,
                    itemsNumber = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
                    selectedPackage = null, // PDV delivery.
                    seller = SynchronizedItems.CartSeller(ITM_SELLER_ID, ITM_SELLER_NAME),
                    shippingPrice = paymentMethodUseCase.getItmShippingFees(),
                    status = OrderResponse.OrderStatus.SENT_BO,
                    usedLoyaltyAmount = cashbackAmount,
                    voucherAmount = vouchersAmount,
                    valuations = null // Unused in PaymentRecap.
                )
            ),
            billingAddress = addressesViewModel.get()?.billingAddress,
            shippingAddress = addressesViewModel.get()?.shippingAddress,
            smsInfos = SmsInfos(recapUseCase.isDeliveryConfirmationOn, recapUseCase.phoneNumber),
            valuations = Valorization(
                totalDiscount = shoppingCartSummary.valorization?.totalDiscount,
                totalLoyaltyCardBenefit = shoppingCartSummary.valorization?.totalLoyaltyBenefit,
                collectors = shoppingCartSummary.valorization?.collectors
                    ?: emptyList()
            )
        )

        compositeDisposable += getOrderValidationUseCase.orderWasPaid(orderRecap, orderId)
            .subscribeOn(ItmSchedulers.computation())
            .observeOn(ItmSchedulers.mainThread())
            .doOnError(Timber::e)
            .subscribe({
                onlinePaymentDone()
            }, {
                isOnlinePaymentRequested = false
                Timber.e(it)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${this::class.java.simpleName}.orderWasPaid()"
                )
                tagOrderFailure(it)
            })
    }

    fun onlinePaymentDone() {
        isOnlinePaymentRequested = false
        tagOrderSuccess()
        singleEvent.pushEvent(SingleEvent.GotoOrderRecap)
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    private fun buildPackagesItems(): List<AutobindedViewModel> {
        val list = mutableListOf<AutobindedViewModel>()
        paymentMethodUseCase.pickedPackages.entries.forEachIndexed { index, (seller, pkgs) ->
            list.add(
                CartHeaderViewModel(
                    sellerId = seller.id,
                    sellerName = seller.name ?: "",
                    cartNumber = index + if (paymentMethodUseCase.hasItmDeliveries) 2 else 1,
                    cartsCount = totalCommandUseCase.sellerCount,
                    price = seller.amount ?: 0.0,
                    productCount = totalCommandUseCase.getProductCount(seller.id),
                    clearCart = null
                )
            )

            list.add(PaymentDeliveryFeesViewModel(pkgs))
        }
        return list
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        orderRecapUseCase.cartItems = shoppingCart.getItems(ALL).toList()
        refreshData()
    }

    private fun refreshData() {
        if (paymentMethodUseCase.paymentTypes.contains(ONLINE)) {
            compositeDisposable += incidentsUseCase.fetchIncidentByType(PEL)
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                    val title = if (it.statusIncidents == LIVE) R.string.incidents_pel_title
                    else R.string.incidents_pel_title_closed
                    val message = when {
                        it.statusIncidents != LIVE -> R.string.incidents_pel_end

                        shoppingCart.countUniqueMkp != 0 ||
                            paymentMethodUseCase.paymentTypes == listOf(ONLINE) ->
                            R.string.incidents_pel_with_payment_online_only

                        else -> R.string.incidents_pel_with_differents_payment_modes
                    }
                    showError(
                        DialogUIState(
                            title = title,
                            message = message,
                            primaryLabel = R.string.close_dialog,
                            primaryAction = ::dismissError,
                            traceId = null,
                            supportCode = null
                        )
                    )
                }, {
                    Timber.e(it.toString())
                })
        }

        // initAddresses
        compositeDisposable += checkoutAddressesUseCase.getCheckoutAddresses()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ (billingAddress, shippingAddress, pickupAddress) ->
                addressesViewModel.set(
                    OrderRecapAddressesViewHolder(
                        userProfile.getAccount()?.firstName,
                        userProfile.getAccount()?.lastName,
                        billingAddress = billingAddress,
                        shippingAddress = shippingAddress,
                        pickUpAddress = pickupAddress,
                        isSectionHeaderVisible = true
                    )
                )
            }, { Timber.e(it) })

        if (isItmReductionsVisible) {
            compositeDisposable += itmReductionsUseCase.getVouchersAvailableAmount()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    if (it != 0.0) {
                        PaymentVouchersViewModel(it, resources, itmReductionsUseCase).let {
                            coupons.set(it)
                            isCouponsVisible.set(it.isShown)
                        }
                    }
                }, { Timber.e(it) })
        }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
        cashback?.onCleared()
    }

    /***************
     *   Tags
     ***************/
    private fun tagOrderFailure(throwable: Throwable) {
        if (throwable is UnavailableServiceException) {
            singleEvent.pushEvent(SingleEvent.TagOrderFailedTimeout)
        }
    }

    private fun tagOrderSuccess() {
        singleEvent.pushEvent(
            SingleEvent.TagOrderSuccess(
                itmOrderId = orderRecapUseCase.getItmOrderId() ?: "",
                totalPrice = totalCommandUseCase.totalPayableValue,
                orderData = orderRecapUseCase.orderRecap,
                orderType = orderRecapUseCase.getOrderType(),
                cartItmItems = orderRecapUseCase.getItmSellerItems(),
                orderId = orderRecapUseCase.orderRecap?.id ?: "",
                itmOrderValue = orderRecapUseCase.itmOrderTotalAmount
            )
        )
    }

    private fun OrderErrorCode.toAction(): (() -> Unit) = when (this) {
        OrderErrorCode.FULL_SLOT,
        OrderErrorCode.UNAVAILABLE_SLOT,
        OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
        OrderErrorCode.SLOT_NOT_FOUND -> ({ dismissErrorRedirectTo(SingleEvent.BackToDeliveries) })

        // Payment (null)
        OrderErrorCode.INVALID_ORDER_AMOUNT,
        OrderErrorCode.ONLINE_PAYMENT_NOT_SUPPORTED,
        OrderErrorCode.ONLINE_PAYMENT_UNAVAILABLE,
        OrderErrorCode.REFUSED_PAYMENT -> ::dismissError

        OrderErrorCode.LOYALTY_BALANCE_EXCEEDED -> (
            {
                resetCashback()
                dismissError()
            }
            )

        // Panier
        else -> ({ dismissErrorRedirectTo(SingleEvent.BackToCart) })
    }

    private fun ValidationErrorCode.toAction(): (() -> Unit) = when (this) {
        ValidationErrorCode.ORDER_ALREADY_CREATED,
        ValidationErrorCode.DUPLICATED_PAYMENT ->
            ({ dismissErrorRedirectTo(SingleEvent.BackToHome) })

        else -> ::dismissError
    }
}

@Suppress("ComplexMethod")
private fun OrderErrorCode.toTitle(throwable: Throwable) = when (this) {
    OrderErrorCode.EMPTY_CART -> R.string.payment_error_empty_cart_title
    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND -> R.string.payment_error_timeslot_full_title
    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED -> R.string.payment_error_loyalty_balance_title
    OrderErrorCode.INVALID_ORDER_AMOUNT -> R.string.payment_error_cart_amount_title
    OrderErrorCode.BASKET_NOT_SYNC -> R.string.payment_error_cart_changed_title

    else -> when {
        this == OrderErrorCode.MAX_AMOUNT_EXCEEDED && throwable is MaxAmountExceededException ->
            getStringI18N(
                R.string.payment_error_max_amount_title,
                PriceFormatter.format(price = throwable.maxAmount)
            )
        this == OrderErrorCode.MAX_VOLUME_EXCEEDED && throwable is MaxVolumeExceededException ->
            getStringI18N(
                R.string.payment_error_restriction_title,
                throwable.formatMaxVolume()
            )
        this == OrderErrorCode.MIN_AMOUNT_NOT_REACHED &&
            throwable is MinAmountNotReachedException ->
            getStringI18N(
                R.string.payment_error_min_amount_title,
                PriceFormatter.format(price = throwable.minAmount)
            )

        this == OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED &&
            throwable is MaxItemsNumberExceededException ->
            getStringI18N(
                R.string.payment_error_cart_big_title,
                throwable.maxItems
            )

        else -> R.string.payment_error_default_cart_title
    }
}

private fun OrderErrorCode.toMessage() = when (this) {
    OrderErrorCode.EMPTY_CART -> R.string.payment_error_empty_cart_message
    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND -> R.string.payment_error_timeslot_full_message
    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED -> R.string.payment_error_loyalty_balance_message
    OrderErrorCode.INVALID_ORDER_AMOUNT -> R.string.payment_error_cart_amount_message
    OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED -> R.string.payment_error_cart_big_message
    OrderErrorCode.BASKET_NOT_SYNC -> R.string.payment_error_cart_changed_message
    OrderErrorCode.MAX_VOLUME_EXCEEDED -> R.string.payment_error_restriction_message
    OrderErrorCode.MAX_AMOUNT_EXCEEDED -> R.string.payment_error_max_amount_message
    OrderErrorCode.MIN_AMOUNT_NOT_REACHED -> R.string.payment_error_min_amount_message
    else -> R.string.payment_error_default_cart_message
}

private fun OrderErrorCode.toActionLabel() = when (this) {
    OrderErrorCode.EMPTY_CART,
    OrderErrorCode.MAX_VOLUME_EXCEEDED,
    OrderErrorCode.MAX_AMOUNT_EXCEEDED,
    OrderErrorCode.MIN_AMOUNT_NOT_REACHED -> R.string.payment_error_cta_return_cart

    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND -> R.string.payment_error_cta_choose_timeslot

    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED,
    OrderErrorCode.INVALID_ORDER_AMOUNT,
    OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED -> R.string.ok

    OrderErrorCode.BASKET_NOT_SYNC -> R.string.payment_error_cta_check

    else -> R.string.retry
}

private fun ValidationErrorCode.toTitle() = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT ->
        R.string.payment_error_unknown_status_title

    ValidationErrorCode.REFUSED_PAYMENT -> R.string.payment_error_refused_payment_title

    ValidationErrorCode.PAYMENT_SESSION_EXPIRED -> R.string.payment_error_session_expired_title

    ValidationErrorCode.REFUSED_PAYMENT_CARD ->
        R.string.payment_error_refused_payment_card_title

    ValidationErrorCode.INVALID_PAYMENT_CARD ->
        R.string.payment_error_invalid_payment_card_title

    else -> R.string.payment_error_payment_refused_title
}

private fun ValidationErrorCode.toMessage() = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT ->
        R.string.payment_error_unknown_status_message

    ValidationErrorCode.REFUSED_PAYMENT -> R.string.payment_error_refused_payment_message

    ValidationErrorCode.PAYMENT_SESSION_EXPIRED ->
        R.string.payment_error_session_expired_message

    ValidationErrorCode.REFUSED_PAYMENT_CARD ->
        R.string.payment_error_refused_payment_card_message

    ValidationErrorCode.INVALID_PAYMENT_CARD ->
        R.string.payment_error_invalid_payment_card_message

    else -> R.string.payment_error_payment_refused_message
}

private fun ValidationErrorCode.toActionLabel() = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT -> R.string.payment_error_cta_return_home

    else -> R.string.retry
}

private fun DeliveryMethod.PaymentOption.Method.toLabel() = getStringI18N(
    when (this) {
        DeliveryMethod.PaymentOption.Method.CHECK -> R.string.payment_method_check
        DeliveryMethod.PaymentOption.Method.CARD -> R.string.payment_method_card
    }
)

class PaymentViewModelFactory(
    private val userProfile: UserProfile,
    private val itmReductionsUseCase: UseItmReductionsUseCase,
    private val paymentMethodUseCase: PaymentMethodUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val paymentUseCase: PaymentUseCase,
    private val getOrderValidationUseCase: GetOrderValidationUseCase,
    private val getCheckoutStockChangedUseCase: GetCheckoutStockChangedUseCase,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val shoppingCartSummary: ShoppingCartSummary,
    private val recapUseCase: RecapUseCase,
    private val orderRecapUseCase: OrderRecapUseCase,
    private val resources: AndroidResources,
    private val shoppingCart: ShoppingCart,
    private val incidentsUseCase: IncidentsUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>) = PaymentViewModel(
        userProfile,
        itmReductionsUseCase,
        paymentMethodUseCase,
        totalCommandUseCase,
        checkoutAddressesUseCase,
        paymentUseCase,
        getOrderValidationUseCase,
        resources,
        getCheckoutStockChangedUseCase = getCheckoutStockChangedUseCase,
        chooseDeliveryUseCase = chooseDeliveryUseCase,
        shoppingCartSummary = shoppingCartSummary,
        recapUseCase = recapUseCase,
        orderRecapUseCase = orderRecapUseCase,
        shoppingCart = shoppingCart,
        incidentsUseCase = incidentsUseCase
    ) as T
}
