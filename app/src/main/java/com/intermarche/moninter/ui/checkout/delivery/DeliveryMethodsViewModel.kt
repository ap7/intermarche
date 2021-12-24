package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Context
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase.Deliveries
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.BackToCart
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.CheckoutRecap
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.ClosedShelf
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.DeliveryServiceProviders
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.MKPPackagesSeller
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.PopupBag
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsRedirections.RecapAddress
import com.intermarche.moninter.ui.checkout.isAboveMinimumOrder
import com.intermarche.moninter.ui.checkout.shipping.OwnBagsDialogViewModel
import com.intermarche.moninter.ui.shared.composable.EmptyStateModel
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.toLiveData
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
    private val ownBagsUseCase: OwnBagsChoiceUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext
) : ViewModel(), LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    val isCartFooterVisible = FeatureFlippingConfig.isMkpV2Enabled()
    val isCartHeaderVisible = FeatureFlippingConfig.isMkpV2Enabled()

    val actionNavigate = LiveEvent<DeliveryMethodsRedirections>()

    var showMessageDelete = false

    val isValid = MutableLiveData<Boolean>(false)
    val isLoading = MutableLiveData<Boolean>(false)

    var accessMode: Store.AccessMode? = null

    /** AccessMode, TimeSlotId */
    val selectedTimeSlot = MutableLiveData<Pair<Store.AccessMode, Int>>()

    val selectedSlot: DeliveryMethod.TimeSlot?
        get() = chooseDeliveryUseCase.getSlot(
            selectedTimeSlot.value?.second,
            selectedTimeSlot.value?.first
        )

    val progressDeletingVisible = MutableLiveData(false)

    fun getCartPrice() = totalCommandUseCase.getCartPrice(ITM_SELLER_ID)
    fun getProductCount() = totalCommandUseCase.getProductCount(ITM_SELLER_ID)

    private val count = MutableLiveData<Int>()
    private val savings = MutableLiveData<Double>()

    var cartFooterViewModel: CartFooterViewModel = CartFooterViewModel(
        price = totalCommandUseCase.totalPayable.toLiveData(),
        count = count,
        savings = savings,
        nextTextId = MutableLiveData(R.string.next),
        isValid = isValid,
        isLoading = isLoading,
        clickAction = ::goToNextScreen
    )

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
            this
        )

        count.value = totalCommandUseCase.count
        savings.value = totalCommandUseCase.savings
    }

    val finishWithResult = MutableLiveData<Pair<Int, FilledSynchronizedItems?>>()

    fun resetAccessMode(accessMode: Store.AccessMode) {
        this.accessMode = accessMode
        chooseDeliveryUseCase.resetAccessMode(accessMode)
        ownBagsUseCase.applySavedUserChoice()
        deselectTimeSlot()
    }

    fun deleteCumbersomeProducts() {
        removeItemsForDeliveryUseCase.removeCumbersomeItems()
        onCumbersomeDeletionEvent.value = true
    }

    fun getClosedRayonItems(): List<ShoppingCart.Item> {
        return removeItemsForDeliveryUseCase.getClosedRayonItems(
            selectedTimeSlot.value?.first,
            selectedTimeSlot.value?.second
        )
    }

    fun deselectTimeSlot() {
        isValid.value = false
        selectedTimeSlot.value = null
    }

    fun retryStepOne(
        itemsToDelete: List<ShoppingCart.Item> = emptyList(),
        accessMode: Store.AccessMode? = null,
        successCallback: (() -> Unit)? = null
    ) {
        progressDeletingVisible.value = true
        compositeDisposable += getDeliveriesUseCase.retryStepOne(itemsToDelete, accessMode)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                refreshTimeSlots(it)
                successCallback?.invoke()
                progressDeletingVisible.value = false
            }, { throwable ->
                progressDeletingVisible.value = false
                when (throwable) {
                    is ShoppingCartConflictFoundException -> {
                        finishWithResult.value = Pair(
                            DeliveryMethodsActivity.DELETE_CLOSED_RAYON_RESULT_CODE,
                            throwable.synchronizedItems
                        )
                    }
                    is UnauthorizedException ->
                        Timber.d("Token initialize failed, user will be logged out")
                    is GetDeliveriesUseCase.MinModeOrderAmountException ->
                        deselectTimeSlot()
                    else -> {
                        finishWithResult.value = Pair(Activity.RESULT_CANCELED, null)
                    }
                }
            })
    }

    private fun refreshTimeSlots(deliveries: Deliveries) {
        chooseDeliveryUseCase.refreshDeliveries(deliveries)
        resetData()
    }

    fun selectTimeSlot(accessMode: Store.AccessMode, timeSlot: DeliveryMethod.TimeSlot) {
        selectedTimeSlot.value = Pair(accessMode, timeSlot.id)

        if (timeSlot.rayonTimeSlots.isNotEmpty()) {
            actionNavigate.pushEvent(ClosedShelf)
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
                    chooseDeliveryUseCase.getSelectedMethod()?.serviceProvidersMetaData
                        ?: emptyList(),
                    slot.serviceProviders
                )
            }

            if (!FeatureFlippingConfig.isMkpV2Enabled()) {
                goToNextScreen()
            } else {
                isValid.value = true
            }
        }
    }

    fun removeUnavailableItemsAndReselect(items: List<ShoppingCart.Item>) {
        retryStepOne(
            itemsToDelete = items,
            accessMode = selectedTimeSlot.value?.first,
            successCallback = {
                if (chooseDeliveryUseCase.hasMkpDeliveries && !chooseDeliveryUseCase.hasItmDeliveries) {
                    actionNavigate.pushEvent(MKPPackagesSeller(doFinish = true))
                    return@retryStepOne
                }
                val accessMode = selectedTimeSlot.value?.first
                val timeSlot = selectedSlot
                if (timeSlot != null && accessMode != null) {
                    showMessageDelete = true
                    selectTimeSlot(accessMode, timeSlot)
                } else {
                    deselectTimeSlot()
                }
            }
        )
    }

    fun getInvalidState(accessMode: Store.AccessMode): EmptyStateModel? {
        val imageRef = when (accessMode) {
            Store.AccessMode.DRIVE -> R.drawable.img_drive
            Store.AccessMode.DRIVE24 -> R.drawable.img_drive24
            Store.AccessMode.PICKUP -> R.drawable.img_pickup
            Store.AccessMode.SHIPPING -> R.drawable.img_shipping
        }

        return chooseDeliveryUseCase.getMethod(accessMode)?.let { deliveryMethod ->
            if (!deliveryMethod.isAboveMinimumOrder(getCartPrice())) {
                EmptyStateModel(
                    title = getStringI18N(
                        R.string.delivery_empty_state_title,
                        PriceFormatter.format(price = deliveryMethod.minAmount)
                    ),
                    imageRef = imageRef,
                    desc = R.string.delivery_empty_state_msg
                )
            } else deliveryMethod.errors.firstOrNull()?.let {
                EmptyStateModel(
                    title = R.string.information,
                    desc = when (it) {
                        is DeliveryMethod.Error.VolumeConflict ->
                            getStringI18N(
                                R.string.payment_max_volume_error_empty_state,
                                it.authorizedVolume.toString()
                            )
                        is DeliveryMethod.Error.AuthorizedPaymentTypes ->
                            R.string.delivery_method_error_authorized_payment
                    },
                    imageRef = imageRef,
                    primaryActionLabel = R.string.payment_max_volume_cta,
                    primaryAction = { actionNavigate.pushEvent(BackToCart) }
                )
            }
        }
    }

    fun getOwnBagsItemViewModel(accessMode: Store.AccessMode): OwnBagsItemViewModel {
        return OwnBagsItemViewModel(accessMode, ownBagsUseCase)
    }

    fun getOwnBagsDialogViewModel(): OwnBagsDialogViewModel {
        return OwnBagsDialogViewModel(this, ownBagsUseCase)
    }

    fun goToNextScreen() {
        if (ownBagsUseCase.userHasToChoose()) {
            actionNavigate.pushEvent(PopupBag)
            return
        }

        val servicesProviders = chooseDeliveryUseCase.getDeliveryServiceProviders()

        val next = if (servicesProviders.size > 1 && FeatureFlippingConfig.isLadEnabled()) {
            DeliveryServiceProviders
        } else if (FeatureFlippingConfig.isMkpV2Enabled()) {
            if (chooseDeliveryUseCase.hasMkpDeliveries) {
                MKPPackagesSeller()
            } else {
                RecapAddress
            }
        } else {
            CheckoutRecap(showMessageDelete)
        }

        actionNavigate.pushEvent(next)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onStart() {
        ownBagsUseCase.applySavedUserChoice()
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
    object DeliveryServiceProviders : DeliveryMethodsRedirections()
    class MKPPackagesSeller(val doFinish: Boolean = false) : DeliveryMethodsRedirections()
    class CheckoutRecap(val showMessageDelete: Boolean) : DeliveryMethodsRedirections()
    object RecapAddress : DeliveryMethodsRedirections()
    object PopupBag : DeliveryMethodsRedirections()
    object ClosedShelf : DeliveryMethodsRedirections()
    object BackToCart : DeliveryMethodsRedirections()
}

/**
 * This viewmodel provides data for the delivery methods pager. It can be deleted and refreshed
 * after a retryStepOne call.
 */
class DeliveryMethodsViewModel(
    chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    totalCommandUseCase: TotalCommandUseCase,
    private val parentViewModel: DeliveryMethodsMainViewModel
) {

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
        clearCart = null
    )

    val cumbersome get() = removeItemsForDeliveryUseCase.getCumbersomeItems()

    fun getBenefitExpirationDate(): ZonedDateTime? =
        removeItemsForDeliveryUseCase.getBenefitExpirationDate()

    fun onPageSelected(position: Int) {
        parentViewModel.resetAccessMode(getDeliveryMethod(position).accessMode)
    }

    fun getSelectedPageIndex(): Int {
        return deliveryMethodsList.indexOfFirst { it.accessMode == parentViewModel.accessMode }
    }

    fun getDeliveryMethod(position: Int): DeliveryMethod {
        return deliveryMethodsList.get(position)
    }

    fun getTabName(position: Int, context: Context): String {
        return getDeliveryMethod(position).toTitle(context)
    }
}

class DeliveryMethodsMainViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val ownBagsUseCase: OwnBagsChoiceUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T = DeliveryMethodsMainViewModel(
        chooseDeliveryUseCase,
        removeItemsForDeliveryUseCase,
        totalCommandUseCase,
        getDeliveriesUseCase,
        ownBagsUseCase,
        tagManager,
        tagContext
    ) as T
}
