package com.intermarche.moninter.ui.checkout.payment

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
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
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.checkout.newcheckout.OnlineOrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.checkout.ShoppingCartSummary
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity.Companion.PAYLINE_TOKEN_PARAMETER_NAME
import com.intermarche.moninter.ui.checkout.recap.OrderRecapAddressesViewHolder
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.toLiveData
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.security.InvalidParameterException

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
        private val shoppingCart: ShoppingCart) : ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val actionOpenUrl = MutableLiveData<String>()
    val actionOpenActivity = MutableLiveData<ActivityType>()
    val actionShowExceptionDialog = MutableLiveData<String>()
    val actionHandleOrderError = MutableLiveData<Throwable>()
    val eventPlaceOrder = MutableLiveData<Boolean>()

    //tags
    val orderSuccess = MutableLiveData<OrderData>()
    val orderFailed = MutableLiveData<Throwable>()

    var billingAddressViewModel: BillingUserAddressViewModel? = null
    var addressesViewModel: OrderRecapAddressesViewHolder? = null

    var cashback = CashbackViewModel(itmReductionsUseCase)

    val discount = DiscountViewModel(itmReductionsUseCase, resources)

    val termsOfService = TermsOfServiceViewModel(userProfile, chooseDeliveryUseCase.hasItmDeliveries, chooseDeliveryUseCase.hasMkpDeliveries) { url -> actionOpenUrl.postValue(url) }

    val paymentDetails = ObservableField<PaymentDetailsViewModel>()

    var coupons: PaymentVouchersViewModel? = null

    private val paymentMethodViewModel = PaymentMethodViewModel(
            parentViewModel = this,
            paymentMethodUseCase = paymentMethodUseCase)

    val scrollToPosition = ObservableInt(-1)

    val items = ObservableArrayList<AutobindedViewModel>()

    val discountAmount get() = itmReductionsUseCase.discountAmount
    val vouchersAmount get() = itmReductionsUseCase.vouchersAmount
    val cashbackAmount get() = itmReductionsUseCase.cashbackAmount


    val isOldFooter = !FeatureFlippingConfig.isMarketplacev2Enabled()
    val isLoading = MutableLiveData<Boolean>(false)

    private val isValid = MediatorLiveData<Boolean>()

    init {
        isValid.addSource(termsOfService.isTosChecked) { updateIsValid() }
        isValid.addSource(paymentMethodViewModel.isValid) { updateIsValid() }
    }

    var footerViewModel = CartFooterViewModel(
            price = totalCommandUseCase.totalPayable.toLiveData(),
            count = MutableLiveData(totalCommandUseCase.count),
            savings = MutableLiveData(totalCommandUseCase.savings),
            nextTextId = R.string.payment_cta,
            isValid = isValid,
            isLoading = isLoading,
            clickAction = ::order)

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

    fun isOnlinePayment(): Boolean {
        return paymentMethodViewModel.selectedPaymentType == DeliveryMethod.PaymentOption.Type.ONLINE
    }

    fun isCashbackUsed(): Boolean = cashbackAmount > 0.0

    //TODO : Check if we have proper feedback to user on why validation failed for the cases cashback.isValid() == false and paymentDetails.get().isValid == false
    fun validate(): Boolean {
        if (!(termsOfService.validateTos()
                        && formValidator.validateForm()
                        && cashback.isValid()
                        && paymentMethodViewModel.validate()
                        && paymentDetails.get().let { it == null || it.isValid }
                        )) {
            return false
        }

        paymentMethodUseCase.validateAmount(totalCommandUseCase.totalPayableValue)

        return true
    }

    fun resetCashback() {
        cashback.reset()
    }

    fun scrollTo(child: AutobindedViewModel) {
        scrollToPosition.set(items.indexOf(child))
    }

    fun scrollToBottom() {
        scrollToPosition.set(items.size - 1)
    }

    fun order() {
        if (isLoading.value == true) {
            return
        }
        isLoading.value = true
        try {
            if (!validate()) {
                isLoading.value = false
                return
            }
        } catch (e: PaymentMethodUseCase.OnlineMaxOrderAmountReachedException) {
            actionShowExceptionDialog.value = resources.getString(
                    R.string.shopping_cart_validation_warning_max_dialog_msg,
                    PriceFormatter.format(price = e.maxOrderAmount))
            isLoading.value = false
            return
        }

        eventPlaceOrder.value = true
        doOrderRequest()
    }

    private fun doOrderRequest() {
        val observable = if (isOnlinePayment()) {
            paymentUseCase.placeOrderOnline() // -> val paymentType: String, val url: String)
        } else {
            paymentUseCase.placeOrderOffline()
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
                                   actionOpenActivity.value = if (url.contains(PAYLINE_TOKEN_PARAMETER_NAME))
                                       ActivityType.PAYLINE_WEBVIEW
                                   else ActivityType.PAYMENT_WEBVIEW
                               } else {
                                   actionOpenActivity.value = ActivityType.ORDER_RECAP
                               }
                               //Tags
                               if (!isOnlinePayment()) {
                                   tagOrderSuccess()
                               }
                           }, {
                               actionHandleOrderError.value = it
                               if (!isOnlinePayment()) {
                                   tagOrderFailure(it)
                               }
                           })
    }

    // Paybox case.
    fun onPayboxPaymentDone(orderId: String?) {
        if (orderId == null) {
            return
        }

        val orderRecap = if (FeatureFlippingConfig.isMarketplacev2Enabled())
            OrderData(
                    id = orderId,
                    amount = totalCommandUseCase.totalPayableValue,
                    paymentType = OrderPlaced.PaymentOption.Type.ONLINE.name,
                    // only one ITM order in this case.
                    orders = listOf(OrderResponse.Order(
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
                            valuations = null// Unused in PaymentRecap.
                    )),
                    billingAddress = addressesViewModel?.billingAddress,
                    shippingAddress = addressesViewModel?.shippingAddress,
                    smsInfos = SmsInfos(recapUseCase.isDeliveryConfirmationOn, recapUseCase.phoneNumber),
                    valuations = Valorization(totalDiscount = shoppingCartSummary.valorization?.totalDiscount,
                                              totalLoyaltyCardBenefit = shoppingCartSummary.valorization?.totalLoyaltyBenefit,
                                              collectors = shoppingCartSummary.valorization?.collectors
                                                      ?: emptyList())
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
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.orderWasPaid()")
                               tagOrderFailure(it)
                           })
    }

    fun onlinePaymentDone() {
        isOnlinePaymentRequested = false
        tagOrderSuccess()
        actionOpenActivity.value = ActivityType.ORDER_RECAP
    }

    fun getCheckoutStockChangedProducts(productIds: List<String>): List<ShoppingCart.Item> {
        return getCheckoutStockChangedUseCase.execute(productIds)
    }

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

    private fun updateIsValid() {
        isValid.value = termsOfService.isTosChecked.value == true
                && paymentMethodViewModel.isValid.value == true
    }

    private fun refreshItems() {
        var list = ArrayList<AutobindedViewModel>()

        if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            buildItems(list)
        } else {
            buildItemsOld(list)
        }
        items.clear()
        items.addAll(list)
    }

    private fun buildItems(list: MutableList<AutobindedViewModel>) {
        if (paymentMethodUseCase.hasItmDeliveries) {
            buildItmCartHeader(list)
            buildTogglesItems(list)
        }

        buildPackagesItems(list)
        buildAddressesItem(list)
        buildPaymentMethodsItems(list)
    }

    private fun buildItemsOld(list: MutableList<AutobindedViewModel>) {
        buildTogglesItems(list)
        buildOldPaymentDetailsItem(list)
        buildOldShippingAddressItem(list)
        buildPaymentMethodsItems(list)
    }

    private fun buildItmCartHeader(list: MutableList<AutobindedViewModel>) {
        list.add(CartHeaderViewModel(
                sellerId = ITM_SELLER_ID,
                sellerName = ITM_SELLER_NAME,
                cartsCount = totalCommandUseCase.sellerCount,
                cartNumber = 1,
                productCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
                price = totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
                clearCart = null))

        list.add(PaymentDeliveryFeesViewModel(chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(), chooseDeliveryUseCase.getSelectedMethod()?.let { ShippingExtraCostViewModel(it) }, paymentMethodUseCase.itmFees))
    }

    private fun buildTogglesItems(list: MutableList<AutobindedViewModel>) {
        list.add(ItemSeparatorViewModel())
        // Discount
        list.add(discount)
        if (coupons?.isShown == true) {
            coupons?.let { list.add(it) }
        }
        list.add(ItemSeparatorViewModel())

        // Cashback
        if (cashback.isShown) {
            list.add(cashback)
            list.add(ItemSeparatorViewModel())
        }
    }

    private fun buildPackagesItems(list: MutableList<AutobindedViewModel>) {
        paymentMethodUseCase.pickedPackages.entries.forEachIndexed { index, (seller, pkgs) ->
            list.add(CartHeaderViewModel(
                    sellerId = seller.id,
                    sellerName = seller.name ?: "",
                    cartNumber = index + if (paymentMethodUseCase.hasItmDeliveries) 2 else 1,
                    cartsCount = totalCommandUseCase.sellerCount,
                    price = seller.amount ?: 0.0,
                    productCount = totalCommandUseCase.getProductCount(seller.id),
                    clearCart = null))

            list.add(PaymentDeliveryFeesViewModel(pkgs, chooseDeliveryUseCase.getDeliveryServiceProviderMetadatas(), chooseDeliveryUseCase.getSelectedMethod()?.let { ShippingExtraCostViewModel(it) }))
        }
    }

    private fun buildAddressesItem(list: MutableList<AutobindedViewModel>) {
        addressesViewModel?.let {
            list.add(it)
            list.add(ItemSeparatorViewModel())
        }
    }

    private fun buildOldShippingAddressItem(list: MutableList<AutobindedViewModel>) {
        billingAddressViewModel?.let {
            list.add(it)
            list.add(ItemSeparatorViewModel())
        }
    }

    private fun buildOldPaymentDetailsItem(list: MutableList<AutobindedViewModel>) {
        paymentDetails.get()?.let {
            list.add(it)
            list.add(ItemSeparatorViewModel())
        }
    }

    private fun buildPaymentMethodsItems(list: MutableList<AutobindedViewModel>) {
        list.add(paymentMethodViewModel)

        list.add(object : AutobindedViewModel {
            override val layout: Int = R.layout.alcohol_law_layout
            override val variable: Int = BR.model
        })
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        orderRecapUseCase.cartItems = shoppingCart.getItems(ALL).toList()
        refreshData()
    }

    private fun refreshData() {
        if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            compositeDisposable += totalCommandUseCase.totalPayable
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe {
                        paymentDetails.set(PaymentDetailsViewModel(
                                totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
                                paymentMethodUseCase.itmFees,
                                itmReductionsUseCase.cashbackAmount,
                                itmReductionsUseCase.discountAmount,
                                itmReductionsUseCase.vouchersAmount))
                        val index = items.indexOfFirst { it is PaymentDetailsViewModel }
                        if (index >  -1) {
                            items.set(index, paymentDetails.get())
                        } else {
                            refreshItems()
                        }
                    }
        }

        //initAddresses
        compositeDisposable += checkoutAddressesUseCase.getCheckoutAddresses()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ (billingAddress, shippingAddress, pickupAddress) ->
                               if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
                                   addressesViewModel = OrderRecapAddressesViewHolder(
                                           userProfile.getAccount()?.firstName,
                                           userProfile.getAccount()?.lastName,
                                           billingAddress = billingAddress,
                                           shippingAddress = shippingAddress,
                                           pickUpAddress = pickupAddress,
                                           isSectionHeaderVisible = true)
                               } else {
                                   billingAddressViewModel = BillingUserAddressViewModel(
                                           billingAddress,
                                           { actionOpenActivity.postValue(ActivityType.EDIT_BILLING_ADDRESS) },
                                           R.string.payment_billing_address)
                               }
                               refreshItems()
                           }, {
                               Timber.e(it)
                               items.clear()
                               items.add(EmptyStateViewModel(
                                       titleRes = it.toCommonErrorStringRes(),
                                       actions = listOf(ActionViewModel(
                                               actionRes = R.string.retry,
                                               isPrimary = false,
                                               onClick = ::refreshData))
                               ))
                           })

        compositeDisposable += itmReductionsUseCase.getVouchersAvailableAmount()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               if (it != 0.0) {
                                   coupons = PaymentVouchersViewModel(it, resources, itmReductionsUseCase)
                                   refreshItems()
                               }
                           }, { Timber.e(it) })
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
        cashback.onCleared()
    }

    enum class ActivityType {
        EDIT_BILLING_ADDRESS,
        ORDER_RECAP,
        PAYLINE_WEBVIEW,
        PAYMENT_WEBVIEW;
    }

    /***************
     *   Tags
     ***************/
    private fun tagOrderFailure(throwable: Throwable) {
        if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            orderFailed.postValue(throwable)
        }
    }

    private fun tagOrderSuccess() {
        if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            orderSuccess.postValue(orderRecapUseCase.orderRecap)
        }
    }
}

class PaymentViewModelFactory(private val userProfile: UserProfile,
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
                              private val shoppingCart: ShoppingCart
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>) = PaymentViewModel(userProfile,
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
                                                                                  shoppingCart = shoppingCart) as T
}
