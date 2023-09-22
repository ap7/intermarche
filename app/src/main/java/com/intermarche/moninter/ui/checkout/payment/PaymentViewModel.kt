package com.intermarche.moninter.ui.checkout.payment

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetCheckoutStockChangedUseCase
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.OrderResponse
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.SmsInfos
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException
import com.intermarche.moninter.domain.checkout.ValidationErrorCode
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
import com.intermarche.moninter.domain.order.PaypalPaymentException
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
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.checkout.orderrecap.OrderRecapAddressesViewHolder
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity.Companion.PAYLINE_TOKEN_PARAMETER_NAME
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.checkout.toLabel
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.htmlRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("LongParameterList")
class PaymentViewModel(
    private val userProfile: UserProfile,
    private val itmReductionsUseCase: UseItmReductionsUseCase,
    private val paymentMethodUseCase: PaymentMethodUseCase,
    val totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val paymentUseCase: PaymentUseCase,
    private val resources: AndroidResources,
    val formValidator: FormValidator = FormValidator(),
    private val getCheckoutStockChangedUseCase: GetCheckoutStockChangedUseCase,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val recapUseCase: RecapUseCase,
    val orderRecapUseCase: OrderRecapUseCase,
    private val incidentsUseCase: IncidentsUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), LifecycleObserver {
    data class PaymentUIState(
        val error: DialogUIState? = null,
        val isOnlineErrorWarningVisible: Boolean = false,
        val errorPaymentFallback: DialogUIState? = null,
        val errorStockChangedItems: List<ShoppingCart.Item>? = null,
        val footerUiState: CheckoutFooterUiState = CheckoutFooterUiState(),
    )

    sealed class SingleEvent {
        data class OpenUrl(val url: String) : SingleEvent()
        data class GotoEditBillingAddress(val address: BillingAddress) : SingleEvent()
        object GotoOrderRecap : SingleEvent()
        data class GotoPaylineWebview(
            val url: String,
            val isCashbackUsed: Boolean,
            val isRetry: Boolean,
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
            val cartItmItems: List<ShoppingCart.Item>,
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
        chooseDeliveryUseCase.hasMkpDeliveries,
    ) { url ->
        singleEvent.pushEvent(
            SingleEvent.OpenUrl(url),
        )
    }
    val isFrFlavor: ObservableBoolean = ObservableBoolean(isFrFlavor())

    val coupons = ObservableField<PaymentVouchersViewModel>()
    val isCouponsVisible = ObservableBoolean(false)

    val paymentMethodViewModel = PaymentMethodViewModel(
        parentViewModel = this,
        paymentMethodUseCase = paymentMethodUseCase,
    )

    val itmCartHeaderViewModel = if (hasItmDeliveries) {
        CartHeaderViewModel(
            sellerId = ITM_SELLER_ID,
            sellerName = ITM_SELLER_NAME,
            cartsCount = totalCommandUseCase.sellerCount,
            cartNumber = 1,
            productCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
            price = totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
            clearCart = null,
        )
    } else {
        null
    }

    var itmPaymentDeliveryFeesViewModel: PaymentDeliveryFeesViewModel? = null

    val scrollToChild = ObservableInt(-1)

    val mkpItems = buildPackagesItems()

    val discountAmount get() = itmReductionsUseCase.discountAmount
    val vouchersAmount get() = itmReductionsUseCase.vouchersAmount
    val cashbackAmount get() = itmReductionsUseCase.cashbackAmount

    private var isLoading: Boolean
        get() = state.value.footerUiState.isLoading
        set(value) {
            _state.update { s ->
                s.copy(
                    footerUiState = s.footerUiState.copy(
                        isLoading = value,
                    ),
                )
            }
        }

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

    fun validate(): Boolean {
        // Call these separately to display error labels.
        val isTosValid = termsOfService.validateTos()
        val isPaymentMethodValid = paymentMethodViewModel.validate()
        val isFormValid = formValidator.validateForm()
        val isReductionValid = !hasItmDeliveries || itmReductionsUseCase.isValid()

        return isTosValid && isPaymentMethodValid && isFormValid && isReductionValid
    }

    private fun resetCashback() {
        cashback?.reset()
    }

    fun scrollToPaymentMethod() {
        scrollToChild.set(R.id.payment_methods)
    }

    fun scrollToCashback() {
        scrollToChild.set(R.id.payment_cashback)
    }

    private fun retryPayment(
        paymentType: DeliveryMethod.PaymentOption.Type,
        exceptional: Boolean? = null,
    ) {
        paymentMethodUseCase.setPayment(paymentType)
        order(isExceptionalFallback = exceptional)
    }

    private fun dismissError() {
        _state.update { it.copy(error = null) }
    }

    private fun dismissErrorRedirectTo(event: SingleEvent) {
        dismissError()
        clearOnBack()
        singleEvent.pushEvent(event)
    }

    fun dismissErrorStockChanged() {
        _state.update { it.copy(errorStockChangedItems = null) }
    }

    internal fun order(isExceptionalFallback: Boolean? = null) {
        if (isLoading) {
            return
        }

        isLoading = true
        if (!validate()) {
            isLoading = false
            return
        }
        singleEvent.pushEvent(SingleEvent.TagPlaceOrder)

        viewModelScope.launch(backgroundDispatcher) {
            val res = if (paymentMethodUseCase.isOnlinePayment) {
                paymentUseCase.placeOrderOnline(isRetry = paymentAttemptDone).onSuccess { url ->
                    paymentRedirectionUrl = url
                    withContext(Dispatchers.Main) {
                        singleEvent.pushEvent(
                            if (url.contains(PAYLINE_TOKEN_PARAMETER_NAME)) {
                                SingleEvent.GotoPaylineWebview(
                                    url,
                                    isCashbackUsed(),
                                    paymentAttemptDone,
                                )
                            } else {
                                SingleEvent.GotoPayboxWebview(url, isCashbackUsed())
                            },
                        )
                    }
                }
            } else {
                paymentUseCase.placeOrderOffline(isExceptionalFallback = isExceptionalFallback)
                    .onSuccess {
                        withContext(Dispatchers.Main) {
                            tagOrderSuccess()
                            singleEvent.pushEvent(SingleEvent.GotoOrderRecap)
                        }
                    }.onFailure { withContext(Dispatchers.Main) { tagOrderFailure(it) } }
            }

            res.onFailure { withContext(Dispatchers.Main) { handleOrderError(it) } }

            isLoading = false
        }
    }

    private fun handleOrderError(throwable: Throwable?) {
        paymentAttemptDone = true
        paymentMethodViewModel.selectedPaymentType = paymentMethodUseCase.selectedPaymentType

        when (throwable) {
            is OrderExceptionalPaymentRecommended ->
                showRetryPaymentElements(
                    throwable.traceId,
                    throwable.errorCode.toSupportCode(),
                    true,
                )

            is OrderOnlinePaymentNotRecommendedException ->
                showRetryPaymentElements(
                    throwable.traceId,
                    throwable.errorCode.toSupportCode(),
                    false,
                )

            is PaypalPaymentException -> handlePayPalError(throwable)

            is OrderBadRequestException -> showError(
                DialogUIState(
                    titleResData = throwable.errorCode.toTitle(throwable),
                    messageRes = throwable.errorCode.toMessage(),
                    primaryActionLabelRes = throwable.errorCode.toActionLabel(),
                    primaryAction = throwable.errorCode.toAction(),
                    supportCode = throwable.errorCode.toSupportCode(),
                    traceId = throwable.traceId,
                ),
            )

            is UnavailableProductException -> showError(
                DialogUIState(
                    titleRes = R.string.checkout_conflict_dialog_tunel2_title,
                    messageRes = R.string.checkout_conflict_dialog_tunel2_msg,
                    primaryActionLabelRes = R.string.checkout_conflict_dialog_tunel2_cta,
                    primaryAction = { dismissErrorRedirectTo(SingleEvent.BackToCart) },
                    supportCode = null,
                    traceId = throwable.traceId,
                ),
            )

            is StockChangedProductsCheckout -> _state.update {
                it.copy(
                    errorStockChangedItems = getCheckoutStockChangedUseCase
                        .execute(throwable.productsId).ifEmpty { it.errorStockChangedItems },
                )
            }

            else -> showError(
                DialogUIState(
                    titleRes = R.string.payment_error_default_cart_title,
                    messageRes = R.string.payment_error_default_cart_message,
                    primaryActionLabelRes = R.string.retry,
                    primaryAction = ::dismissError,
                    supportCode = orderExceptionToSupportCode(throwable),
                    traceId = (throwable as? ApiException)?.traceId,
                ),
            )
        }
    }

    private fun handlePayPalError(exception: PaypalPaymentException) {
        showError(
            DialogUIState(
                titleRes = R.string.payment_error_invalid_payment_card_title,
                messageRes = R.string.payment_error_payment_refused_paypal_message,
                primaryActionLabelRes = R.string.retry,
                primaryAction = ::dismissError,
                supportCode = exception.errorCode.toSupportCode(),
                traceId = exception.traceId,
            ),
        )
    }

    fun handlePaymentError(throwable: Throwable?) {
        paymentAttemptDone = true
        paymentMethodViewModel.selectedPaymentType = paymentMethodUseCase.selectedPaymentType

        if (throwable is ValidationBadRequestException) {
            when (throwable.errorCode) {
                ValidationErrorCode.EXCEPTIONAL_PAYMENT_RECOMMENDED ->
                    showRetryPaymentElements(
                        throwable.traceId,
                        throwable.errorCode.toSupportCode(),
                        true,
                    )

                ValidationErrorCode.ONLINE_PAYMENT_NOT_RECOMMENDED ->
                    showRetryPaymentElements(
                        throwable.traceId,
                        throwable.errorCode.toSupportCode(),
                        false,
                    )

                else -> showError(
                    DialogUIState(
                        titleRes = throwable.errorCode.toTitle(),
                        messageRes = throwable.errorCode.toMessage(),
                        primaryActionLabelRes = throwable.errorCode.toActionLabel(),
                        primaryAction = throwable.errorCode.toAction(),
                        supportCode = throwable.errorCode.toSupportCode(),
                        traceId = throwable.traceId,
                    ),
                )
            }
        } else {
            showError(
                DialogUIState(
                    titleRes = R.string.payment_error_payment_refused_title,
                    messageRes = R.string.payment_error_payment_refused_message,
                    primaryActionLabelRes = R.string.retry,
                    primaryAction = ::dismissError,
                    supportCode = validateExceptionToSupportCode(throwable),
                    traceId = (throwable as? ApiException)?.traceId,
                ),
            )
        }
    }

    fun handlePayboxPaymentError(status: CBPaymentStatus?) {
        val title = when (status) {
            CBPaymentStatus.FAIL_SECURITY,
            CBPaymentStatus.FAIL,
            ->
                R.string.payment_error_payment_refused_check_card_title

            CBPaymentStatus.TIMEOUT ->
                R.string.payment_error_session_expired_title

            // CBPaymentStatus.ERROR ->
            else ->
                R.string.payment_error_payment_refused_title
        }
        val message = when (status) {
            CBPaymentStatus.FAIL_SECURITY,
            CBPaymentStatus.FAIL,
            ->
                R.string.payment_error_payment_refused_check_card_message

            CBPaymentStatus.TIMEOUT ->
                R.string.payment_error_session_expired_message

            // CBPaymentStatus.ERROR ->
            else ->
                R.string.payment_error_payment_refused_message
        }

        showError(
            DialogUIState(
                titleRes = title,
                messageRes = message,
                primaryActionLabelRes = R.string.retry,
                primaryAction = ::dismissError,
                traceId = null,
                supportCode = null,
            ),
        )
    }

    private fun showRetryPaymentElements(
        traceId: String?,
        supportCode: String?,
        exceptional: Boolean,
    ) {
        paymentMethodUseCase.fallbackPaymentOption?.let { paymentOption ->
            _state.update {
                it.copy(
                    errorPaymentFallback = DialogUIState(
                        titleRes = null,
                        messageResData = if (exceptional) {
                            htmlRes(
                                R.string.payment_online_error_fallback_store_msg,
                                paymentOption.methods.joinToString(", ") { it.toLabel() },
                            )
                        } else {
                            stringRes(R.string.payment_online_error_fallback_msg)
                        },
                        primaryActionLabelRes = R.string.payment_online_error_fallback_store_cta,
                        primaryAction = {
                            _state.update { it.copy(errorPaymentFallback = null) }
                            retryPayment(paymentOption.type, exceptional)
                        },
                        secondaryActionLabelRes = R.string.payment_online_error_fallback_retry_cta,
                        secondaryAction = {
                            _state.update { it.copy(errorPaymentFallback = null) }
                            retryPayment(ONLINE)
                        },
                        traceId = traceId,
                        supportCode = supportCode,
                    ),
                )
            }
        } ?: run { handleOrderError(Exception("no fallback payment type")) }
    }

    // Paybox case.
    fun onPayboxPaymentDone(orderId: String?) = viewModelScope.launch(backgroundDispatcher) {
        if (orderId == null) {
            return@launch
        }

        val totalCommand = totalCommandUseCase.totalCommand.first()

        val orderRecap = OrderResponse(
            id = orderId,
            amount = totalCommand.balance,
            paymentType = ONLINE,
            // only one ITM order in this case.
            orders = listOf(
                OrderResponse.Order(
                    id = orderId,
                    backOfficeOrderId = orderId,
                    status = OrderResponse.OrderStatus.SENT_BO,
                    catalog = CatalogType.PDV,
                    seller = SynchronizedItems.CartSeller(ITM_SELLER_ID, ITM_SELLER_NAME),
                    amount = totalCommand.total,
                    paidAmount = totalCommand.balance,
                    totalBriAmount = totalCommand.savings,
                    usedLoyaltyAmount = cashbackAmount,
                    voucherAmount = vouchersAmount,
                    discountCodeAmount = discountAmount,
                    itemsCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
                    deliveryType = chooseDeliveryUseCase.getChosenAccessMode(),
                    deliveryCost = totalCommand.preparationCost ?: totalCommand.shippingCost,
                    volumeExtraCost = totalCommand.volumeCost,
                    housingExtraCost = totalCommand.housingCost,
                    mkpShippingType = null,
                ),
            ),
            billingAddress = addressesViewModel.get()?.billingAddress,
            shippingAddress = addressesViewModel.get()?.shippingAddress,
            smsInfos = SmsInfos(recapUseCase.isDeliveryConfirmationOn, recapUseCase.phoneNumber),
            valuations = paymentUseCase.valuations,
        )

        paymentUseCase.orderWasPaid(orderRecap)
        withContext(Dispatchers.Main) {
            onlinePaymentDone()
        }
    }

    fun onlinePaymentDone() {
        isOnlinePaymentRequested = false
        tagOrderSuccess()
        singleEvent.pushEvent(SingleEvent.GotoOrderRecap)
    }

    fun clearOnBack() {
        compositeDisposable.clear()
        cashback?.onCleared()
        paymentMethodUseCase.clearPaymentChoices()
        itmReductionsUseCase.clearItmReductionsPaymentChoices()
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
                    clearCart = null,
                ),
            )

            list.add(PaymentDeliveryFeesViewModel(pkgs))
        }
        return list
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        if (hasItmDeliveries) {
            viewModelScope.launch {
                itmPaymentDeliveryFeesViewModel = PaymentDeliveryFeesViewModel(
                    chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(),
                    chooseDeliveryUseCase.getSelectedMethod()
                        ?.let { ShippingExtraCostViewModel(it) },
                    totalCommandUseCase.totalCommand.first(),
                )
            }
        }

        _state.update { s ->
            s.copy(
                footerUiState = s.footerUiState.copy(
                    isPaymentStep = true,
                    actionLabelRes = R.string.payment_cta,
                    onClick = ::order,
                ),
            )
        }
        refreshData()
    }

    suspend fun doOnStart() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            _state.update { s ->
                s.copy(
                    footerUiState = s.footerUiState.copyTotalCommand(totalCommand),
                )
            }
        }
    }

    private fun refreshData() {
        if (paymentMethodUseCase.paymentTypes.contains(ONLINE)) {
            compositeDisposable += incidentsUseCase.fetchIncidentByType(PEL)
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                    val title = if (it.statusIncidents == LIVE) {
                        R.string.incidents_pel_title
                    } else {
                        R.string.incidents_pel_title_closed
                    }
                    val message = when {
                        it.statusIncidents != LIVE -> R.string.incidents_pel_end

                        chooseDeliveryUseCase.hasMkpDeliveries ||
                            paymentMethodUseCase.paymentTypes == listOf(ONLINE) ->
                            R.string.incidents_pel_with_payment_online_only

                        else -> R.string.incidents_pel_with_differents_payment_modes
                    }
                    showError(
                        DialogUIState(
                            titleRes = title,
                            messageRes = message,
                            primaryActionLabelRes = R.string.close_dialog,
                            primaryAction = ::dismissError,
                            traceId = null,
                            supportCode = null,
                        ),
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
                        isSectionHeaderVisible = true,
                    ),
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
                totalPrice = orderRecapUseCase.orderRecap?.amount ?: 0.0,
                orderData = orderRecapUseCase.orderRecap,
                orderType = orderRecapUseCase.getOrderType(),
                cartItmItems = orderRecapUseCase.getItmSellerItems(),
                orderId = orderRecapUseCase.orderRecap?.id ?: "",
                itmOrderValue = orderRecapUseCase.itmOrderTotalAmount,
            ),
        )
    }

    private fun OrderErrorCode.toAction(): (() -> Unit) = when (this) {
        OrderErrorCode.FULL_SLOT,
        OrderErrorCode.UNAVAILABLE_SLOT,
        OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
        OrderErrorCode.SLOT_NOT_FOUND,
        -> ({ dismissErrorRedirectTo(SingleEvent.BackToDeliveries) })

        // Payment (null)
        OrderErrorCode.INVALID_ORDER_AMOUNT,
        OrderErrorCode.ONLINE_PAYMENT_NOT_SUPPORTED,
        OrderErrorCode.ONLINE_PAYMENT_UNAVAILABLE,
        OrderErrorCode.REFUSED_PAYMENT,
        -> ::dismissError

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
        ValidationErrorCode.DUPLICATED_PAYMENT,
        ->
            ({ dismissErrorRedirectTo(SingleEvent.BackToHome) })

        else -> ::dismissError
    }
}

@Suppress("CyclomaticComplexMethod")
private fun OrderErrorCode.toTitle(throwable: Throwable) = when (this) {
    OrderErrorCode.EMPTY_CART -> stringRes(R.string.payment_error_empty_cart_title)
    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND,
    -> stringRes(R.string.payment_error_timeslot_full_title)

    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED -> stringRes(
        R.string.payment_error_loyalty_balance_title,
    )

    OrderErrorCode.INVALID_ORDER_AMOUNT -> stringRes(R.string.payment_error_cart_amount_title)
    OrderErrorCode.BASKET_NOT_SYNC -> stringRes(R.string.payment_error_cart_changed_title)

    else -> when {
        this == OrderErrorCode.MAX_AMOUNT_EXCEEDED && throwable is MaxAmountExceededException ->
            stringRes(
                R.string.payment_error_max_amount_title,
                PriceFormatter.format(price = throwable.maxAmount),
            )

        this == OrderErrorCode.MAX_VOLUME_EXCEEDED && throwable is MaxVolumeExceededException ->
            stringRes(
                R.string.payment_error_restriction_title,
                throwable.formatMaxVolume(),
            )

        this == OrderErrorCode.MIN_AMOUNT_NOT_REACHED &&
            throwable is MinAmountNotReachedException ->
            stringRes(
                R.string.payment_error_min_amount_title,
                PriceFormatter.format(price = throwable.minAmount),
            )

        this == OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED &&
            throwable is MaxItemsNumberExceededException ->
            stringRes(
                R.string.payment_error_cart_big_title,
                throwable.maxItems,
            )

        else -> stringRes(R.string.payment_error_default_cart_title)
    }
}

private fun OrderErrorCode.toMessage(): Int = when (this) {
    OrderErrorCode.EMPTY_CART -> R.string.payment_error_empty_cart_message
    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND,
    -> R.string.payment_error_timeslot_full_message

    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED -> R.string.payment_error_loyalty_balance_message
    OrderErrorCode.INVALID_ORDER_AMOUNT -> R.string.payment_error_cart_amount_message
    OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED -> R.string.payment_error_cart_big_message
    OrderErrorCode.BASKET_NOT_SYNC -> R.string.payment_error_cart_changed_message
    OrderErrorCode.MAX_VOLUME_EXCEEDED -> R.string.payment_error_restriction_message
    OrderErrorCode.MAX_AMOUNT_EXCEEDED -> R.string.payment_error_max_amount_message
    OrderErrorCode.MIN_AMOUNT_NOT_REACHED -> R.string.payment_error_min_amount_message
    else -> R.string.payment_error_default_cart_message
}

private fun OrderErrorCode.toActionLabel(): Int = when (this) {
    OrderErrorCode.EMPTY_CART,
    OrderErrorCode.MAX_VOLUME_EXCEEDED,
    OrderErrorCode.MAX_AMOUNT_EXCEEDED,
    OrderErrorCode.MIN_AMOUNT_NOT_REACHED,
    -> R.string.payment_error_cta_return_cart

    OrderErrorCode.FULL_SLOT,
    OrderErrorCode.UNAVAILABLE_SLOT,
    OrderErrorCode.UNAVAILABLE_DELIVERY_SLOT,
    OrderErrorCode.SLOT_NOT_FOUND,
    -> R.string.payment_error_cta_choose_timeslot

    OrderErrorCode.LOYALTY_BALANCE_EXCEEDED,
    OrderErrorCode.INVALID_ORDER_AMOUNT,
    OrderErrorCode.MAX_ITEMS_NUMBER_EXCEEDED,
    -> R.string.ok

    OrderErrorCode.BASKET_NOT_SYNC -> R.string.payment_error_cta_check

    else -> R.string.retry
}

private fun ValidationErrorCode.toTitle(): Int = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT,
    ->
        R.string.payment_error_unknown_status_title

    ValidationErrorCode.REFUSED_PAYMENT -> R.string.payment_error_refused_payment_title

    ValidationErrorCode.PAYMENT_SESSION_EXPIRED -> R.string.payment_error_session_expired_title

    ValidationErrorCode.REFUSED_PAYMENT_CARD ->
        R.string.payment_error_refused_payment_card_title

    ValidationErrorCode.INVALID_PAYMENT_CARD ->
        R.string.payment_error_invalid_payment_card_title

    ValidationErrorCode.REFUSED_PAYPAL_PAYMENT ->
        R.string.payment_error_invalid_payment_card_title

    else -> R.string.payment_error_payment_refused_title
}

private fun ValidationErrorCode.toMessage(): Int = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT,
    ->
        R.string.payment_error_unknown_status_message

    ValidationErrorCode.REFUSED_PAYMENT -> R.string.payment_error_refused_payment_message

    ValidationErrorCode.PAYMENT_SESSION_EXPIRED ->
        R.string.payment_error_session_expired_message

    ValidationErrorCode.REFUSED_PAYMENT_CARD ->
        R.string.payment_error_refused_payment_card_message

    ValidationErrorCode.INVALID_PAYMENT_CARD ->
        R.string.payment_error_invalid_payment_card_message

    ValidationErrorCode.REFUSED_PAYPAL_PAYMENT ->
        R.string.payment_error_payment_refused_paypal_message

    else -> R.string.payment_error_payment_refused_message
}

private fun ValidationErrorCode.toActionLabel(): Int = when (this) {
    ValidationErrorCode.ORDER_ALREADY_CREATED,
    ValidationErrorCode.DUPLICATED_PAYMENT,
    -> R.string.payment_error_cta_return_home

    else -> R.string.retry
}

@Suppress("LongParameterList")
class PaymentViewModelFactory(
    private val userProfile: UserProfile,
    private val itmReductionsUseCase: UseItmReductionsUseCase,
    private val paymentMethodUseCase: PaymentMethodUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val paymentUseCase: PaymentUseCase,
    private val getCheckoutStockChangedUseCase: GetCheckoutStockChangedUseCase,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val recapUseCase: RecapUseCase,
    private val orderRecapUseCase: OrderRecapUseCase,
    private val resources: AndroidResources,
    private val incidentsUseCase: IncidentsUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>) = PaymentViewModel(
        userProfile,
        itmReductionsUseCase,
        paymentMethodUseCase,
        totalCommandUseCase,
        checkoutAddressesUseCase,
        paymentUseCase,
        resources,
        getCheckoutStockChangedUseCase = getCheckoutStockChangedUseCase,
        chooseDeliveryUseCase = chooseDeliveryUseCase,
        recapUseCase = recapUseCase,
        orderRecapUseCase = orderRecapUseCase,
        incidentsUseCase = incidentsUseCase,
    ) as T
}
