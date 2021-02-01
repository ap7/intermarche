package com.intermarche.moninter.ui.checkout.payment

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.*
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.checkout.*
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.account.management.address.BillingUserAddressViewModel
import com.intermarche.moninter.ui.checkout.recap.OrderRecapAddressesViewHolder
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.toLiveData
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class PaymentViewModelFactory(private val userProfile: UserProfile,
                              private val itmReductionsUseCase: UseItmReductionsUseCase,
                              private val paymentMethodUseCase: PaymentMethodUseCase,
                              private val totalCommandUseCase: TotalCommandUseCase,
                              private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
                              private val resources: AndroidResources
    ): ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>)
        = PaymentViewModel(userProfile, itmReductionsUseCase, paymentMethodUseCase,
            totalCommandUseCase, checkoutAddressesUseCase, resources) as T
}

class PaymentViewModel(
        userProfile: UserProfile,
        private val itmReductionsUseCase: UseItmReductionsUseCase,
        private val paymentMethodUseCase: PaymentMethodUseCase,
        private val totalCommandUseCase: TotalCommandUseCase,
        private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
        resources: AndroidResources,
        val formValidator: FormValidator = FormValidator()): ViewModel(), LifecycleObserver {

    /* *********************************************
     * Exposed values
     * *********************************************/
    val actionOpenUrl = MutableLiveData<String>()
    val actionOpenActivity = MutableLiveData<ActivityType>()

    var billingAddressViewModel: BillingUserAddressViewModel? = null
    var addressesViewModel: OrderRecapAddressesViewHolder? = null

    var cashback = CashbackViewModel(itmReductionsUseCase)

    val discount = DiscountViewModel(itmReductionsUseCase, resources)

    val termsOfService = TermsOfServiceViewModel(userProfile) { url -> actionOpenUrl.postValue(url) }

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

    //TODO : Check if we have proper feedback to user on why validation failed for the cases cashback.isValid() == false and paymentDetails.get().isValid == false
    fun validate(): Boolean {
        val testValidate = termsOfService.validateTos()
                && formValidator.validateForm()
                && cashback.isValid()
                && paymentDetails.get()!!.isValid
                && paymentMethodViewModel.isValid()

        return testValidate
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

    val isOldFooter = !FeatureFlippingConfig.isMarketplacev2Enabled()

    var footerViewModel = CartFooterViewModel(
            price = totalCommandUseCase.totalPayable.toLiveData(),
            count = MutableLiveData(totalCommandUseCase.count),
            savings = MutableLiveData(totalCommandUseCase.savings),
            nextTextId = R.string.payment_cta,
            isValid = termsOfService.isTosChecked,
            isLoading = MutableLiveData<Boolean>(false),
            clickAction = null)

    /* *********************************************
     * Internal
     * *********************************************/
    private val compositeDisposable = CompositeDisposable()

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

        list.add(PaymentDeliveryFeesViewModel(paymentMethodUseCase.itmFees, true))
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
        paymentMethodUseCase.pickedPackages?.entries?.forEachIndexed { index, (seller, pkgs) ->
            list.add(CartHeaderViewModel(
                    sellerId = seller.id,
                    sellerName = seller.name?: "",
                    cartNumber = index + if (paymentMethodUseCase.hasItmDeliveries) 2 else 1,
                    cartsCount = totalCommandUseCase.sellerCount,
                    price = seller.amount ?: 0.0,
                    productCount = totalCommandUseCase.getProductCount(seller.id),
                    clearCart = null))

            list.add(PaymentDeliveryFeesViewModel(pkgs))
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

        list.add(object: AutobindedViewModel {
            override val layout: Int = R.layout.alcohol_law_layout
            override val variable: Int = BR.model
        })
    }

    /* *********************************************
     * Lifecycle
     * *********************************************/
    init {
        if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            compositeDisposable += totalCommandUseCase.totalPayable.subscribe {
                paymentDetails.set(PaymentDetailsViewModel(
                        totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
                        paymentMethodUseCase.itmFees,
                        itmReductionsUseCase.cashbackAmount,
                        itmReductionsUseCase.discountAmount,
                        itmReductionsUseCase.vouchersAmount))

                refreshItems()
            }
        }

        //initAddresses
        compositeDisposable += checkoutAddressesUseCase.getCheckoutAddresses()
                .subscribe({ (billingAddress, shippingAddress, pickupAddress) ->
                    if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
                        addressesViewModel = OrderRecapAddressesViewHolder(
                                billingAddress = billingAddress,
                                shippingAddress = shippingAddress,
                                pickUpAddress = pickupAddress)
                    } else {
                        billingAddressViewModel = BillingUserAddressViewModel(
                                billingAddress,
                                { actionOpenActivity.postValue(ActivityType.EDIT_BILLING_ADDRESS) },
                                R.string.payment_billing_address)
                    }
                    refreshItems()
                }, { Timber.e(it) })

        compositeDisposable += itmReductionsUseCase.getVouchersAvailableAmount()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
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
        EDIT_BILLING_ADDRESS
    }
}
