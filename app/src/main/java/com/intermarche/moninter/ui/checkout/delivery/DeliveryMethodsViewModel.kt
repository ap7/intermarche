package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.ShoppingCartConflictFoundException
import com.intermarche.moninter.domain.UnauthorizedException
import com.intermarche.moninter.domain.bagmanagement.OwnBagsChoiceUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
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
import com.intermarche.moninter.system.event.LiveEvent
import com.intermarche.moninter.ui.checkout.shipping.OwnBagsDialogViewModel
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

/**
 * This viewModel follow the lifecycle of the activity, and stay alive after a retryStepOne
 * call.
 * It manage lifecycle of the DeliveryMethodsViewModel, which is destroyed and re-created after
 * a retryStepOne
 */
@Suppress("LongParameterList", "TooManyFunctions")
class DeliveryMethodsMainViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val ownBagsUseCase: OwnBagsChoiceUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), DefaultLifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    private val _state = MutableStateFlow(DeliveryMethodsUiState())
    val state: StateFlow<DeliveryMethodsUiState> = _state

    val actionNavigate = LiveEvent<DeliveryMethodsRedirections>()

    var showMessageDelete = false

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

    val deliveryMethodsViewModel = MutableLiveData<DeliveryMethodsViewModel>()

    var onCumbersomeDeletionEvent = MutableLiveData<Boolean>()

    init {
        resetData()
    }

    suspend fun doWhenStarted() = withContext(backgroundDispatcher) {
        totalCommandUseCase.totalCommand.collect { totalCommand ->
            _state.update { s ->
                s.copy(
                    footerUiState = s.footerUiState.copyTotalCommand(totalCommand)
                )
            }
        }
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

        _state.update { s ->
            s.copy(
                isCartFooterVisible = false,
                footerUiState = s.footerUiState.copy(
                    actionLabelRes = R.string.common_continue,
                    onClick = ::goToNextScreen,
                    enabled = false
                )
            )
        }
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
        _state.update { s -> s.copy(footerUiState = s.footerUiState.copy(enabled = false)) }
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
            actionNavigate.pushEvent(DeliveryMethodsRedirections.ClosedShelf)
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

            _state.update { s -> s.copy(footerUiState = s.footerUiState.copy(enabled = true)) }
        }
    }

    fun removeUnavailableItemsAndReselect(items: List<ShoppingCart.Item>) {
        retryStepOne(
            itemsToDelete = items,
            accessMode = selectedTimeSlot.value?.first,
            successCallback = {
                if (chooseDeliveryUseCase.hasMkpDeliveries && !chooseDeliveryUseCase.hasItmDeliveries) {
                    actionNavigate.pushEvent(DeliveryMethodsRedirections.MKPPackagesSeller(doFinish = true))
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
            if (deliveryMethod.minAmount > getCartPrice()) {
                EmptyStateModel(
                    titleResData = stringRes(
                        R.string.delivery_error_min_command_title,
                        PriceFormatter.format(
                            price = deliveryMethod.minAmount,
                            currency = null,
                            round = true
                        )
                    ),
                    imageRef = imageRef,
                    descRes = R.string.delivery_error_min_command_msg
                )
            } else deliveryMethod.errors.firstOrNull()?.let {
                EmptyStateModel(
                    titleRes = R.string.information,
                    descResData = when (it) {
                        is DeliveryMethod.Error.VolumeConflict ->
                            stringRes(
                                R.string.payment_max_volume_error_empty_state,
                                it.authorizedVolume.toString()
                            )
                        is DeliveryMethod.Error.AuthorizedPaymentTypes ->
                            stringRes(R.string.delivery_method_error_authorized_payment)
                    },
                    imageRef = imageRef,
                    primaryActionLabelRes = R.string.payment_max_volume_cta,
                    primaryAction = { actionNavigate.pushEvent(DeliveryMethodsRedirections.BackToCart) }
                )
            } ?: if (deliveryMethod.daysList.isEmpty() &&
                deliveryMethod.serviceStatus != DeliveryMethod.ServiceStatus.IS_NOT_SERVED
            ) {
                EmptyStateModel(
                    titleRes = R.string.delivery_error_empty_title,
                    imageRef = imageRef
                )
            } else null
        }
    }

    suspend fun isShippingOffered(): Boolean {
        return freeShippingConditionUseCase.isShippingOffered()
    }

    fun getOwnBagsItemViewModel(accessMode: Store.AccessMode): OwnBagsItemViewModel {
        return OwnBagsItemViewModel(accessMode, ownBagsUseCase)
    }

    fun getOwnBagsDialogViewModel(): OwnBagsDialogViewModel {
        return OwnBagsDialogViewModel(this, ownBagsUseCase, viewModelScope)
    }

    fun goToNextScreen() {
        if (ownBagsUseCase.userHasToChoose()) {
            actionNavigate.pushEvent(DeliveryMethodsRedirections.PopupBag)
            return
        }

        val servicesProviders = chooseDeliveryUseCase.getDeliveryServiceProviders()

        val next = if (servicesProviders.size > 1) {
            DeliveryMethodsRedirections.DeliveryServiceProviders
        } else if (chooseDeliveryUseCase.hasMkpDeliveries) {
            DeliveryMethodsRedirections.MKPPackagesSeller()
        } else {
            DeliveryMethodsRedirections.RecapAddress
        }

        tagManager.sendCheckoutNext(TagManager.SCREEN_EVENT_CHECKOUT_DRIVE_STEP)
        ownBagsUseCase.getUserChoice()?.let { tagManager.tagUseOwnBags(it) }
        actionNavigate.pushEvent(next)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        ownBagsUseCase.applySavedUserChoice()
    }

    fun setCartFooterVisible(isCartFooterVisible: Boolean) {
        _state.update { it.copy(isCartFooterVisible = isCartFooterVisible) }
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

@Suppress("LongParameterList")
class DeliveryMethodsMainViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    private val totalCommandUseCase: TotalCommandUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val ownBagsUseCase: OwnBagsChoiceUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = DeliveryMethodsMainViewModel(
        chooseDeliveryUseCase,
        removeItemsForDeliveryUseCase,
        totalCommandUseCase,
        getDeliveriesUseCase,
        ownBagsUseCase,
        freeShippingConditionUseCase,
        tagManager,
        tagContext
    ) as T
}
