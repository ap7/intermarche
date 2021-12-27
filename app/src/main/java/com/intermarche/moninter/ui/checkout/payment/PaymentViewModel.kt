package com.intermarche.moninter.ui.checkout.payment

import androidx.annotation.StringRes
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.data.network.checkout.InvalidOrderSnapshotException
import com.intermarche.moninter.data.network.checkout.OnlinePaymentNotSupportedException
import com.intermarche.moninter.data.network.checkout.PaymentCardRefusedException
import com.intermarche.moninter.data.network.checkout.RefusedPaymentCardException
import com.intermarche.moninter.data.network.checkout.RefusedPaymentException
import com.intermarche.moninter.data.network.checkout.SessionExpiredException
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
import com.intermarche.moninter.domain.checkout.OrderPaymentRedirection
import com.intermarche.moninter.domain.checkout.OrderPlacement.SmsInfos
import com.intermarche.moninter.domain.checkout.OrderRecapUseCase
import com.intermarche.moninter.domain.checkout.PaymentMethodUseCase
import com.intermarche.moninter.domain.checkout.PaymentUseCase
import com.intermarche.moninter.domain.checkout.RecapUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.newcheckout.OnlineOrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import com.intermarche.moninter.domain.incidents.IncidentsType.PEL
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.domain.incidents.StatusIncidents.LIVE
import com.intermarche.moninter.domain.order.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.order.MaxAmountExceededException
import com.intermarche.moninter.domain.order.MaxVolumeExceededException
import com.intermarche.moninter.domain.order.MinAmountNotReachedException
import com.intermarche.moninter.domain.order.OnlinePaymentUnavailableException
import com.intermarche.moninter.domain.order.OrderErrorNeedReturnToCart
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.StockChangedProductsCheckout
import com.intermarche.moninter.domain.order.UnavailableProductException
import com.intermarche.moninter.domain.order.UnavailableTimeSlotException
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type.ONLINE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity.Companion.PAYLINE_TOKEN_PARAMETER_NAME
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.GotoEditBillingAddress
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.GotoHome
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.GotoOrderRecap
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.GotoPayboxWebview
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.GotoPaylineWebview
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.OpenUrl
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowBackToCartError
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowBackToCartErrorDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowError
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowErrorDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowErrorMessage
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowLoyaltyExceededDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowPelIncident
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowRetryPaymentDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowShoppingCartStockChangedDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowUnavailableTimeSlotDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.ShowUnsynchronizedCartDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.TagOrderFailedTimeout
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.TagOrderSuccess
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent.TagPlaceOrder
import com.intermarche.moninter.ui.checkout.recap.OrderRecapAddressesViewHolder
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.toLiveData
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.security.InvalidParameterException
import timber.log.Timber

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
    /* *********************************************
     * Exposed values
     * *********************************************/
    sealed class SingleEvent {
        data class OpenUrl(val url: String) : SingleEvent()
        data class GotoEditBillingAddress(val address: BillingAddress) : SingleEvent()
        object GotoOrderRecap : SingleEvent()
        data class GotoPaylineWebview(val url: String, val isCashbackUsed: Boolean) : SingleEvent()
        data class GotoPayboxWebview(val url: String, val isCashbackUsed: Boolean) : SingleEvent()
        data class GotoHome(val action: String? = null) : SingleEvent()
        data class ShowPelIncident(@StringRes val title: Int, @StringRes val message: Int) :
            SingleEvent()

        object ShowRetryPaymentDialog : SingleEvent()
        object ShowUnsynchronizedCartDialog : SingleEvent()
        data class ShowShoppingCartStockChangedDialog(
            val sotkcChangedItems: List<ShoppingCart.Item>
        ) :
            SingleEvent()

        object ShowUnavailableTimeSlotDialog : SingleEvent()
        object ShowLoyaltyExceededDialog : SingleEvent()
        data class ShowBackToCartErrorDialog(@StringRes val titleRes: Int, val message: String) :
            SingleEvent()

        data class ShowBackToCartError(val throwable: Throwable) : SingleEvent()
        data class ShowErrorDialog(@StringRes val titleRes: Int, @StringRes val messageRes: Int) :
            SingleEvent()

        data class ShowError(val throwable: Throwable) : SingleEvent()
        data class ShowErrorMessage(@StringRes val messageRes: Int) : SingleEvent()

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

    val singleEvent = LiveEvent<SingleEvent>()

    val billingAddressViewModel = ObservableField<BillingUserAddressViewModel>()
    val addressesViewModel = ObservableField<OrderRecapAddressesViewHolder>()

    val hasItmDeliveries = paymentMethodUseCase.hasItmDeliveries

    val cashback = if (hasItmDeliveries) CashbackViewModel(itmReductionsUseCase) else null
    val isCashbackVisible = hasItmDeliveries && cashback?.isShown == true

    val discount =
        if (hasItmDeliveries) DiscountViewModel(itmReductionsUseCase, resources) else null

    val termsOfService = TermsOfServiceViewModel(
        this,
        userProfile,
        chooseDeliveryUseCase.hasItmDeliveries,
        chooseDeliveryUseCase.hasMkpDeliveries
    ) { url ->
        singleEvent.pushEvent(
            OpenUrl(url)
        )
    }

    val paymentDetails = ObservableField<PaymentDetailsViewModel>()

    val coupons = ObservableField<PaymentVouchersViewModel>()
    val isCouponsVisible = ObservableBoolean(false)

    val paymentMethodViewModel = PaymentMethodViewModel(
        parentViewModel = this,
        paymentMethodUseCase = paymentMethodUseCase
    )

    val itmCartHeaderViewModel = if (FeatureFlippingConfig.isMkpV2Enabled() && hasItmDeliveries) {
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

    val itmPaymentDeliveryFeesViewModel =
        if (FeatureFlippingConfig.isMkpV2Enabled() && hasItmDeliveries) {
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

    val isOldFooter = !FeatureFlippingConfig.isMkpV2Enabled()
    val isLoading = MutableLiveData<Boolean>(false)

    var footerViewModel = CartFooterViewModel(
        price = totalCommandUseCase.totalPayable.toLiveData(),
        count = MutableLiveData(totalCommandUseCase.count),
        savings = MutableLiveData(totalCommandUseCase.savings),
        nextTextId = MutableLiveData(R.string.payment_cta),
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

    val onlineErrorWarning = MutableLiveData<Boolean>(false)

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

    fun isOnlinePayment(): Boolean {
        return paymentMethodViewModel.selectedPaymentType == ONLINE
    }

    fun isCashbackUsed(): Boolean = cashbackAmount > 0.0

    // TODO : Check if we have proper feedback to user on why validation failed for the cases cashback.isValid() == false and paymentDetails.get().isValid == false
    fun validate(): Boolean {
        // Call these separately to display error labels.
        val isTosValid = termsOfService.validateTos()
        val isPaymentMethodValid = paymentMethodViewModel.validate()
        val isFormValid = formValidator.validateForm()

        return isTosValid && isPaymentMethodValid && isFormValid &&
            paymentDetails.get().let { it == null || it.isValid } &&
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

    fun scrollToBottom() {
        // Alcohol is the element at the bottom of the view.
        scrollToChild.set(R.id.payment_alcohol_banner)
    }

    fun retryPaymentDriveOrder(isOnlinePayment: Boolean) {
        paymentMethodViewModel.selectedPaymentType = if (isOnlinePayment)
            DeliveryMethod.PaymentOption.Type.ONLINE
        else paymentMethodUseCase.paymentFallbackType

        order(isFallback = true)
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
        singleEvent.pushEvent(TagPlaceOrder)
        val serviceProvider = chooseDeliveryUseCase.getSelectedDeliveryServiceProvider()

        val observable = if (isOnlinePayment()) {
            paymentUseCase.placeOrderOnline(serviceProvider)
        } else {
            paymentUseCase.placeOrderOffline(serviceProvider, isFallback = isFallback)
        }

        compositeDisposable += observable
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .doFinally { isLoading.value = false }
            .subscribe({
                if (isOnlinePayment()) {
                    val url = when (it) {
                        is OnlineOrderResponse -> it.url
                        is OrderPaymentRedirection -> it.url
                        else -> throw(InvalidParameterException("No redirection url"))
                    }
                    paymentRedirectionUrl = url
                    singleEvent.pushEvent(
                        if (url.contains(PAYLINE_TOKEN_PARAMETER_NAME))
                            GotoPaylineWebview(url, isCashbackUsed())
                        else GotoPayboxWebview(url, isCashbackUsed())
                    )
                } else {
                    singleEvent.pushEvent(GotoOrderRecap)
                }
                // Tags
                if (!isOnlinePayment()) {
                    tagOrderSuccess()
                }
            }, {
                handleOrderError(it)
                if (!isOnlinePayment()) {
                    tagOrderFailure(it)
                }
            })
    }

    private fun handleOrderError(throwable: Throwable) {
        if (paymentMethodUseCase.isPaymentFallbackAvailable &&
            (
                throwable is OnlinePaymentNotSupportedException ||
                    throwable is OnlinePaymentUnavailableException ||
                    throwable is RefusedPaymentException
                )
        ) {
            showRetryPaymentElements()
        } else when (throwable) {
            is UnavailableProductException -> singleEvent.pushEvent(ShowUnsynchronizedCartDialog)
            is StockChangedProductsCheckout -> singleEvent.pushEvent(
                ShowShoppingCartStockChangedDialog(getCheckoutStockChangedUseCase.execute(throwable.productsId))
            )
            is UnavailableTimeSlotException -> singleEvent.pushEvent(ShowUnavailableTimeSlotDialog)
            is LoyaltyBalanceExceededException -> singleEvent.pushEvent(ShowLoyaltyExceededDialog)

            is MaxVolumeExceededException -> singleEvent.pushEvent(
                ShowBackToCartErrorDialog(
                    titleRes = R.string.information,
                    message = getStringI18N(
                        R.string.payment_max_volume_dialog_error_msg,
                        throwable.formatMaxVolume()
                    )
                )
            )
            is MaxAmountExceededException -> singleEvent.pushEvent(
                ShowBackToCartErrorDialog(
                    titleRes = R.string.information,
                    message = getStringI18N(
                        R.string.payment_max_amount_dialog_error_msg,
                        PriceFormatter.format(price = throwable.maxAmount)
                    )
                )
            )

            is MinAmountNotReachedException -> singleEvent.pushEvent(
                ShowBackToCartErrorDialog(
                    titleRes = R.string.information,
                    message = getStringI18N(
                        R.string.payment_min_amount_dialog_error_msg,
                        PriceFormatter.format(price = throwable.minAmount)
                    )
                )
            )

            is OnlinePaymentNotSupportedException -> singleEvent.pushEvent(
                ShowErrorDialog(
                    titleRes = R.string.payment_validation_error_mean_of_payment_title,
                    messageRes = R.string.payment_validation_error_mean_of_payment_desc
                )
            )

            // TODO 20211130 - RefusedPayment is on Validate, not Order request.
            is RefusedPaymentException,
            is OnlinePaymentUnavailableException ->
                singleEvent.pushEvent(
                    ShowErrorDialog(
                        titleRes = R.string.payment_validation_error_invalid_snapshot_title,
                        messageRes = R.string.payment_validation_error_invalid_snapshot_desc
                    )
                )

            is UnavailableServiceException -> singleEvent.pushEvent(
                GotoHome(action = HomeActivity.SHOW_CHECK_ORDER_STATUS_POPUP)
            )

            is OrderErrorNeedReturnToCart -> {
                if (throwable.needToBeTracked) {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        throwable.throwable,
                        PaymentActivity::class.simpleName.toString()
                    )
                }
                singleEvent.pushEvent(ShowBackToCartError(throwable))
            }

            else -> {
                singleEvent.pushEvent(ShowError(throwable.cause ?: throwable))
            }
        }
    }

    fun handlePaymentError(throwable: Throwable?) {
        if (paymentMethodUseCase.isPaymentFallbackAvailable &&
            (
                throwable is RefusedPaymentException ||
                    throwable is OnlinePaymentNotSupportedException ||
                    throwable is RefusedPaymentCardException ||
                    throwable is MissingTokenException
                )
        ) {
            showRetryPaymentElements()
        } else singleEvent.pushEvent(
            when (throwable) {
                is InvalidOrderSnapshotException,
                is RefusedPaymentException,
                is MissingTokenException ->
                    ShowErrorDialog(
                        R.string.payment_validation_error_invalid_snapshot_title,
                        R.string.payment_validation_error_invalid_snapshot_desc
                    )

                is OnlinePaymentNotSupportedException,
                is RefusedPaymentCardException -> ShowErrorDialog(
                    R.string.payment_validation_error_mean_of_payment_title,
                    R.string.payment_validation_error_mean_of_payment_desc
                )

                is SessionExpiredException -> ShowErrorDialog(
                    R.string.payment_validation_error_session_expired_title,
                    R.string.payment_validation_error_session_expired_desc
                )

                is PaymentCardRefusedException -> ShowErrorDialog(
                    R.string.payment_validation_error_card_refused_title,
                    R.string.payment_validation_error_card_refused_desc
                )

                else -> ShowErrorMessage(R.string.payment_validation_error_drop)
            }
        )
    }

    fun handlePayboxPaymentError(status: CBPaymentStatus?) {
        if (paymentMethodUseCase.isPaymentFallbackAvailable) {
            showRetryPaymentElements()
        } else singleEvent.pushEvent(
            when (status) {
                CBPaymentStatus.FAIL_SECURITY -> ShowErrorDialog(
                    R.string.payment_error_dialog_title_ko_security,
                    R.string.payment_error_dialog_desc_ko_security
                )
                CBPaymentStatus.FAIL -> ShowErrorDialog(
                    R.string.payment_error_dialog_title_ko,
                    R.string.payment_error_dialog_desc_ko
                )
                CBPaymentStatus.TIMEOUT -> ShowErrorDialog(
                    R.string.payment_error_dialog_title_timeout,
                    R.string.payment_error_dialog_desc_timeout
                )
                CBPaymentStatus.ERROR -> ShowErrorDialog(
                    R.string.payment_error_dialog_title_error,
                    R.string.payment_error_dialog_desc_error
                )
                else -> ShowErrorDialog(
                    R.string.payment_error_dialog_title_error,
                    R.string.payment_error_dialog_desc_error
                )
            }
        )
    }

    private fun showRetryPaymentElements() {
        onlineErrorWarning.value = true
        singleEvent.pushEvent(ShowRetryPaymentDialog)
    }

    // Paybox case.
    fun onPayboxPaymentDone(orderId: String?) {
        if (orderId == null) {
            return
        }

        val orderRecap = if (FeatureFlippingConfig.isMkpV2Enabled())
            OrderData(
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
                smsInfos = SmsInfos(
                    recapUseCase.isDeliveryConfirmationOn,
                    recapUseCase.phoneNumber
                ),
                valuations = Valorization(
                    totalDiscount = shoppingCartSummary.valorization?.totalDiscount,
                    totalLoyaltyCardBenefit = shoppingCartSummary.valorization?.totalLoyaltyBenefit,
                    collectors = shoppingCartSummary.valorization?.collectors
                        ?: emptyList()
                )
            ) else null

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
        singleEvent.pushEvent(GotoOrderRecap)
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
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    singleEvent.pushEvent(
                        if (it.statusIncidents == LIVE) {
                            ShowPelIncident(
                                R.string.incidents_pel_title,
                                if (shoppingCart.countUniqueMkp != 0)
                                    R.string.incidents_pel_with_payment_online_only
                                else if (paymentMethodUseCase.paymentTypes == listOf(ONLINE))
                                    R.string.incidents_pel_with_payment_online_only
                                else R.string.incidents_pel_with_differents_payment_modes
                            )
                        } else {
                            ShowPelIncident(
                                R.string.incidents_pel_title_closed,
                                R.string.incidents_pel_end
                            )
                        }
                    )
                }, {
                    Timber.e(it.toString())
                })
        }

        if (!FeatureFlippingConfig.isMkpV2Enabled()) {
            compositeDisposable += totalCommandUseCase.totalPayable
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    paymentDetails.set(
                        PaymentDetailsViewModel(
                            totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
                            paymentMethodUseCase.itmFees,
                            itmReductionsUseCase.cashbackAmount,
                            itmReductionsUseCase.discountAmount,
                            itmReductionsUseCase.vouchersAmount
                        )
                    )
                }
        }

        // initAddresses
        compositeDisposable += checkoutAddressesUseCase.getCheckoutAddresses()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ (billingAddress, shippingAddress, pickupAddress) ->
                if (FeatureFlippingConfig.isMkpV2Enabled()) {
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
                } else {
                    billingAddressViewModel.set(
                        BillingUserAddressViewModel(
                            billingAddress,
                            { singleEvent.pushEvent(GotoEditBillingAddress(billingAddress)) },
                            R.string.payment_billing_address
                        )
                    )
                }
            }, { Timber.e(it) })

        if (hasItmDeliveries) {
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
        if (FeatureFlippingConfig.isMkpV2Enabled() && throwable is UnavailableServiceException) {
            singleEvent.pushEvent(TagOrderFailedTimeout)
        }
    }

    private fun tagOrderSuccess() {
        if (FeatureFlippingConfig.isMkpV2Enabled()) {
            singleEvent.pushEvent(
                TagOrderSuccess(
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
    }
}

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
    override fun <T : ViewModel?> create(modelClass: Class<T>) = PaymentViewModel(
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
