package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableDouble
import androidx.databinding.ObservableInt
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.viewpager2.widget.ViewPager2
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.cart.view.v2.FilledCartViewV2
import com.intermarche.moninter.ui.checkout.*
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.delivery_methods_activity.*
import timber.log.Timber
import java.util.*
import javax.annotation.Resource
import javax.inject.Inject

class DeliveryMethodsViewModel(
        private val checkoutViewModel: CheckoutViewModel,
        private val tagManager: TagManager,
        private val tagContext: TagContext): ViewModel() {

    val isCartFooterVisible = FeatureFlippingConfig.isMarketplacev2Enabled()
    val isCartHeaderVisible = FeatureFlippingConfig.isMarketplacev2Enabled()
    val progressDeletingVisible = MutableLiveData(false)


    val tabsCount = checkoutViewModel.sortedDeliveryMethodList?.size ?: 0
    val isManyTabs = tabsCount > 1

    val selectedTimeSlot = MutableLiveData<Pair<Store.AccessMode, DeliveryMethod.TimeSlot>>()
    val isLoading = MutableLiveData<Boolean>(false)

    var accessMode: Store.AccessMode? = checkoutViewModel.sortedDeliveryMethodList?.firstOrNull()?.accessMode

    val cartPrice = checkoutViewModel.shoppingCart.totalPriceItm
    val cartCount = checkoutViewModel.shoppingCart.countUniqueItm
    var cartHeaderViewModel: CartHeaderViewModel = CartHeaderViewModel(
            sellerId = ITM_SELLER_ID,
            sellerName = ITM_SELLER_NAME,
            cartsCount = checkoutViewModel.shoppingCart.getSellerCount(),
            cartNumber = 1,
            productCount = cartCount,
            price = cartPrice,
            clearCart = null)

    var cartFooterViewModel: CartFooterViewModel = CartFooterViewModel(
        price = checkoutViewModel.totalPayableObservable,
        count = MutableLiveData<Int>(checkoutViewModel.productCount),
        savings = MutableLiveData<Double>(checkoutViewModel.totalDiscountCartBenefit),
        nextTextId = R.string.next,
        isValid = Transformations.map(selectedTimeSlot) { it != null },
        isLoading = isLoading,
        clickAction = ::goToNextScreen)

    val benefitExpirationDate get() = checkoutViewModel.loyaltyBenefitExpirationDate
    val cumbersome get() = checkoutViewModel.cumbersomeProducts

    fun onPageSelected(position: Int) {
        accessMode = getDeliveryMethod(position).accessMode
    }

    fun getSelectedPageIndex(): Int {
        return checkoutViewModel.sortedDeliveryMethodList
                ?.indexOfFirst { it.accessMode == accessMode } ?: 0
    }

    fun getDeliveryMethod(position: Int): DeliveryMethod {
        return checkoutViewModel.sortedDeliveryMethodList!!.get(position)
    }

    fun getTabName(position: Int, context: Context): String? {
        return getDeliveryMethod(position).toTitle(context)
    }


    enum class DeliveryMethodsNextActivityType {
        DELIVERY_SERVICE_PROVIDERS,
        MKP_PACKAGES_SELLER,
        CHECKOUT_RECAP_ACTIVITY;
    }
    val nextActivityToDisplay = MutableLiveData<DeliveryMethodsNextActivityType>()

    var showMessageDelete = false

    fun updateTimeSlotAndGoNextStep(slot: DeliveryMethod.TimeSlot, showMessageDelete: Boolean = false) {
        this.accessMode?.let { accessMode ->
            this.showMessageDelete = showMessageDelete
            selectedTimeSlot.postValue(Pair(accessMode, slot))
            val deliveryMethod = checkoutViewModel.sortedDeliveryMethodList?.find { it.accessMode == accessMode }
            deliveryMethod?.let {
                checkoutViewModel.updateSlot(it, slot)
                tagManager.sendTimeSlotChosen()

                tagContext.updateStoreSelectedSlotDeliveryPartners(
                        checkoutViewModel.getDeliveryServicesProvidersMetaDatas(),
                        checkoutViewModel.getDeliveryServiceProvidersOfSlotPicked())

                if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
                    goToNextScreen()
                }
            }
        }
    }

    private fun goToNextScreen() {
        val next: DeliveryMethodsNextActivityType
        val servicesProviders = checkoutViewModel.getDeliveryServiceProvidersOfSlotPicked()
        if (servicesProviders.size > 1 && FeatureFlippingConfig.isLadEnabled()) {
            next = DeliveryMethodsNextActivityType.DELIVERY_SERVICE_PROVIDERS
        } else if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            if (checkoutViewModel.hasMkpDeliveries) {
                next = DeliveryMethodsNextActivityType.MKP_PACKAGES_SELLER
            } else {
                next = DeliveryMethodsNextActivityType.CHECKOUT_RECAP_ACTIVITY
            }
        } else {
            next = DeliveryMethodsNextActivityType.CHECKOUT_RECAP_ACTIVITY
        }
        nextActivityToDisplay.postValue(next)
    }


    fun retryStepOne(items: List<ShoppingCart.Item> = emptyList(),
                             accessMode: Store.AccessMode? = null): io.reactivex.Observable<GetDeliveriesUseCase.Deliveries> {
        return checkoutViewModel.retryStepOne(items, accessMode)
                .doOnSubscribe { progressDeletingVisible.value = true }
                .doFinally { progressDeletingVisible.value = false }
    }

    fun validateBenefitExpiration(timeSlot: DeliveryMethod.TimeSlot, showBenefitDialog: () -> Unit): Boolean {
        return checkoutViewModel.loyaltyBenefitExpirationDate?.let {
            if (it.isBefore(timeSlot.start)) {
                showBenefitDialog()
                false
            } else true
        } ?: true
    }

    fun getFreshTimeSlot(oldSlotId: Int): DeliveryMethod.TimeSlot? {
        return accessMode?.let { accessMode ->
            checkoutViewModel.checkoutMethods?.deliveryMethods
                    ?.get(accessMode)
                    ?.daysList
                    ?.flatMap { it.timeSlots }
                    ?.find { it.id == oldSlotId }
        }
    }
}

class DeliveryMethodsViewModelFactory(
        private val checkoutViewModel: CheckoutViewModel,
        private val tagManager: TagManager,
        private val tagContext: TagContext) {
    fun supply() = DeliveryMethodsViewModel(
            checkoutViewModel,
            tagManager,
            tagContext)
}
