package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.cart.EmptyShoppingCartException
import com.intermarche.moninter.domain.BagManagementManager
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.remoteconfig.remotePilotPdv.GetRemotePilotPdvUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.CheckoutRecap
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.DeliveryServiceProviders
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.MKPPackagesSeller
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.RecapAddress
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.toLiveData
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

/**
 * This viewModel follow the lifecycle of the activity, and stay alive after a retryStepOne
 * call.
 * It manage lifecycle of the DeliveryMethodsViewModel, which is destroyed and re-created after
 * a retryStepOne
 */
class DeliveryMethodsMainViewModel(
        private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
        private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
        private val totalCommandUseCase: TotalCommandUseCase,
        private val getDeliveriesUseCase: GetDeliveriesUseCase,
        private val tagManager: TagManager,
        private val userProfile: UserProfile,
        private val bagManagementManager: BagManagementManager,
        private val pilotPdvUseCase: GetRemotePilotPdvUseCase,
        private val tagContext: TagContext): ViewModel() {

    private val compositeDisposable = CompositeDisposable()

    val isCartFooterVisible = FeatureFlippingConfig.isMkpV2Enabled()
    val isCartHeaderVisible = FeatureFlippingConfig.isMkpV2Enabled()

    enum class PopupType { CLOSED_SHELFS; }

    val nextActivityToDisplay = LiveEvent<DeliveryMethodsRedirections>()

    var showMessageDelete = false


    val isValid = MutableLiveData<Boolean>(false)
    val isLoading = MutableLiveData<Boolean>(false)

    var accessMode: Store.AccessMode? = null

    /** AccessMode, TimeSlotId */
    val selectedTimeSlot = MutableLiveData<Pair<Store.AccessMode, Int>>()

    val selectedSlot: DeliveryMethod.TimeSlot? get() = chooseDeliveryUseCase.getSlot(selectedTimeSlot.value?.second, selectedTimeSlot.value?.first)

    val progressDeletingVisible = MutableLiveData(false)

    fun getCartPrice() = totalCommandUseCase.getCartPrice(ITM_SELLER_ID)
    fun getProductCount() = totalCommandUseCase.getProductCount(ITM_SELLER_ID)

    private val count = MutableLiveData<Int>()
    private val savings = MutableLiveData<Double>()

    var cartFooterViewModel: CartFooterViewModel = CartFooterViewModel(
            price = totalCommandUseCase.totalPayable.toLiveData(),
            count = count,
            savings = savings,
            nextTextId = R.string.next,
            isValid = isValid,
            isLoading = isLoading,
            clickAction = ::goToNextScreen)

    val deliveryMethodsViewModel = MutableLiveData<DeliveryMethodsViewModel>()

    var onCumbersomeDeletionEvent = MutableLiveData<Boolean>()

    init {
        resetData()
    }

    private fun resetData() {
        val deliveryMethodsList = chooseDeliveryUseCase.sortedDeliveryMethods
        if (!deliveryMethodsList.any { it.accessMode == accessMode }) {
            accessMode = deliveryMethodsList.firstOrNull()?.accessMode
        }

        deliveryMethodsViewModel.value = DeliveryMethodsViewModel(
                chooseDeliveryUseCase,
                removeItemsForDeliveryUseCase,
                totalCommandUseCase,
                this)

        count.value = totalCommandUseCase.count
        savings.value = totalCommandUseCase.savings
    }

    val displayPopup = MutableLiveData<PopupType>()

    val finishWithResult = MutableLiveData<Pair<Int, Intent?>>()

    fun deleteCumbersomeProducts() {
        removeItemsForDeliveryUseCase.removeCumbersomeItems()
        onCumbersomeDeletionEvent.value = true
    }

    fun updateNeedBag(needBag: Boolean) {
        chooseDeliveryUseCase.updateNeedBag(needBag)
    }

    fun getClosedRayonItems(): List<ShoppingCart.Item> {
        return removeItemsForDeliveryUseCase.getClosedRayonItems(
            selectedTimeSlot.value?.first,
            selectedTimeSlot.value?.second)
    }

    fun deselectTimeSlot() {
        isValid.value = false
        selectedTimeSlot.value = null
    }

    fun retryStepOne(
            itemsToDelete: List<ShoppingCart.Item> = emptyList(),
            accessMode: Store.AccessMode? = null,
            successCallback: (()-> Unit)? = null) {
        progressDeletingVisible.value = true
        compositeDisposable += getDeliveriesUseCase.retryStepOne(itemsToDelete, accessMode)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                chooseDeliveryUseCase.refreshDeliveries(it)
                resetData()
                successCallback?.invoke()
                progressDeletingVisible.value = false
            }, { throwable ->
                when(throwable) {
                    is UnauthorizedException ->
                        Timber.d("Token initialize failed, user will be logged out")
                    is GetDeliveriesUseCase.MinModeOrderAmountException ->
                        deselectTimeSlot()
                    is EmptyShoppingCartException ->
                        finishWithResult.value = Pair(Activity.RESULT_CANCELED, null)
                    else -> {
                        val intent = Intent()
                        intent.putExtra(DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_PARAM, throwable)
                        finishWithResult.value = Pair(DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_CODE, intent)
                    }
                }
            })
    }

    fun selectTimeSlot(accessMode: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot) {
        selectedTimeSlot.value = Pair(accessMode, timeSlot.id)

        if (timeSlot.rayonTimeSlots.isNotEmpty()) {
            displayPopup.value = PopupType.CLOSED_SHELFS
            return
        }

        updateTimeSlotAndGoNextStep()
    }

    private fun updateTimeSlotAndGoNextStep() {
        selectedTimeSlot.value?.let { (accessMode, slotId) ->
            chooseDeliveryUseCase.updateSlot(accessMode, slotId)

            tagManager.sendTimeSlotChosen()
            chooseDeliveryUseCase.getSelectedSlot()?.let { slot ->
                tagContext.updateStoreSelectedSlotDeliveryPartners(
                        chooseDeliveryUseCase.getSelectedMethod()?.serviceProvidersMetaData ?: emptyList(),
                        slot.serviceProviders)
            }

            if (!FeatureFlippingConfig.isMkpV2Enabled()) {
                goToNextScreen()
            } else {
                isValid.value = true
            }
        }
    }

    fun removeUnavailableItemsAndReselect(items: List<ShoppingCart.Item>) {
        retryStepOne(itemsToDelete = items, accessMode = selectedTimeSlot.value?.first) {
            val accessMode = selectedTimeSlot.value?.first
            val timeSlot = selectedSlot
            if (timeSlot != null && accessMode != null) {
                showMessageDelete = true
                selectTimeSlot(accessMode, timeSlot)
            } else {
                deselectTimeSlot()
            }
        }
    }

    fun hideNewFeatureBanner() {
        userProfile.hideBagManagementNewFeatureBanner(true)
    }

    fun isBagManagementEnabled(): Single<Boolean> {
        return bagManagementManager.isBagManagementActive(pilotPdvUseCase.getPilotPdv())
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
    }

    fun isNewFeatureBannerHidden(): Boolean {
        return userProfile.isNewFeatureBannerHidden()
    }

    fun refreshItmDeliveries() {
        compositeDisposable += chooseDeliveryUseCase.refreshItmDeliveries()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    resetData()
                }, {
                    finishWithResult.value = Pair(Activity.RESULT_CANCELED, null)
                })
    }

    private fun goToNextScreen() {
        val servicesProviders = chooseDeliveryUseCase.getDeliveryServiceProviders()

        val next = if (servicesProviders.size > 1 && FeatureFlippingConfig.isLadEnabled()) {
            DeliveryServiceProviders
        } else if (FeatureFlippingConfig.isMkpV2Enabled()) {
            if (chooseDeliveryUseCase.hasMkpDeliveries) {
                MKPPackagesSeller
            } else {
                RecapAddress
            }
        } else {
            CheckoutRecap(showMessageDelete)
        }

        nextActivityToDisplay.pushEvent(next)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    fun clearData() {
        chooseDeliveryUseCase.clearData()
    }
}

sealed class DeliveryMethodsRedirections {
    object DeliveryServiceProviders: DeliveryMethodsRedirections()
    object MKPPackagesSeller: DeliveryMethodsRedirections()
    class CheckoutRecap(val showMessageDelete: Boolean): DeliveryMethodsRedirections()
    object RecapAddress: DeliveryMethodsRedirections()
}


/**
 * This viewmodel provides data for the delivery methods pager. It can be deleted and refreshed
 * after a retryStepOne call.
 */
class DeliveryMethodsViewModel(
        chooseDeliveryUseCase: ChooseDeliveryUseCase,
        private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
        totalCommandUseCase: TotalCommandUseCase,
        private val parentViewModel: DeliveryMethodsMainViewModel) {

    private val deliveryMethodsList = chooseDeliveryUseCase.sortedDeliveryMethods

    val tabsCount = deliveryMethodsList.size
    val isManyTabs = tabsCount > 1

    val cartHeaderViewModel: CartHeaderViewModel = CartHeaderViewModel(
            sellerId = ITM_SELLER_ID,
            sellerName = ITM_SELLER_NAME,
            cartsCount = totalCommandUseCase.sellerCount,
            cartNumber = 1,
            productCount = totalCommandUseCase.getProductCount(ITM_SELLER_ID),
            price = totalCommandUseCase.getCartPrice(ITM_SELLER_ID),
            clearCart = null)

    val cumbersome get() = removeItemsForDeliveryUseCase.getCumbersomeItems()

    fun getBenefitExpirationDate(): ZonedDateTime? = removeItemsForDeliveryUseCase.getBenefitExpirationDate()

    fun onPageSelected(position: Int) {
        parentViewModel.accessMode = getDeliveryMethod(position).accessMode
    }

    fun getSelectedPageIndex(): Int {
        return deliveryMethodsList.indexOfFirst { it.accessMode == parentViewModel.accessMode }
    }

    fun getDeliveryMethod(position: Int): DeliveryMethod {
        return deliveryMethodsList.get(position)
    }

    fun getTabName(position: Int, context: Context): String? {
        return getDeliveryMethod(position).toTitle(context)
    }
}

class DeliveryMethodsMainViewModelFactory(
        private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
        private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
        private val totalCommandUseCase: TotalCommandUseCase,
        private val getDeliveriesUseCase: GetDeliveriesUseCase,
        private val tagManager: TagManager,
        private val userProfile: UserProfile,
        private val bagManagementManager: BagManagementManager,
        private val pilotPdvUseCase: GetRemotePilotPdvUseCase,
        private val tagContext: TagContext): ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T = DeliveryMethodsMainViewModel(
            chooseDeliveryUseCase,
            removeItemsForDeliveryUseCase,
            totalCommandUseCase,
            getDeliveriesUseCase,
            tagManager,
            userProfile,
            bagManagementManager,
            pilotPdvUseCase,
            tagContext) as T
}
