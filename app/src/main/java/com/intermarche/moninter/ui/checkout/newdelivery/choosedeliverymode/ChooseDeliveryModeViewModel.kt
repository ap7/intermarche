package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDirections
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
class ChooseDeliveryModeViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val tagManager: TagManager,
    private val resources: AndroidResources,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    sealed class SingleEvent {
        data class BackToCart(
            val error: DeliveryActivity.DeliveryError? = null,
            val reloadDeliveries: Boolean = false,
        ) : SingleEvent()
        data class SelectShippingAddress(
            val shippingAddress: UserAddress? = null,
            val error: DeliveryActivity.DeliveryError? = null,
        ) : SingleEvent()
        data class CreateShippingAddress(
            val address: UserAddress? = null,
            val error: DeliveryActivity.DeliveryError? = null,
        ) : SingleEvent()
        data class ReloadDeliveries(
            val error: DeliveryActivity.DeliveryError? = null,
        ) : SingleEvent()
        data class ToastPositive(@StringRes val messageRes: Int) : SingleEvent()
        data class ToastError(val throwable: Throwable) : SingleEvent()
        data class GoTo(val direction: NavDirections) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _state = MutableStateFlow(ChooseDeliveryModeUiState(isLoading = true))
    val state = _state.asStateFlow()

    var deliveryModes: List<DeliveryModeViewModel> = emptyList()
    private var errorToFix: DeliveryActivity.DeliveryError? = null

    init {
        viewModelScope.launch(backgroundDispatcher) {
            updateDeliveryMethods()
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.BackToCart())
    }

    fun refreshDeliveries() {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update { it.copy(isLoading = true) }
            getDeliveriesUseCase.getDeliveries().onSuccess { deliveries ->
                chooseDeliveryUseCase.refreshDeliveries(deliveries)
                updateDeliveryMethods()
                _state.update { it.copy(isLoading = false, emptyState = null) }
                checkErrorFixed()
            }.onFailure { throwable ->
                when (throwable) {
                    is UnavailableServiceException -> _state.update {
                        it.copy(
                            isLoading = false,
                            emptyState = EmptyStateModel(
                                titleRes = R.string.error_unexpected,
                                imageRef = R.drawable.img_warning_connect,
                                primaryActionLabelRes = R.string.retry,
                                primaryAction = ::refreshDeliveries,
                            ),
                        )
                    }

                    else ->
                        _singleEvent.emit(SingleEvent.BackToCart(reloadDeliveries = true))
                }
            }
        }
    }

    private fun updateDeliveryMethods() {
        deliveryModes = chooseDeliveryUseCase.sortedDeliveryMethods.map {
            when (it.accessMode) {
                Store.AccessMode.SHIPPING ->
                    ShippingModeViewModel(
                        deliveryMethod = it,
                        chooseDeliveryUseCase = chooseDeliveryUseCase,
                        freeShippingConditionUseCase = freeShippingConditionUseCase,
                        editShippingAddressUseCase = editShippingAddressUseCase,
                        tagManager = tagManager,
                        resources = resources,
                        viewModelScope = viewModelScope,
                    )
                Store.AccessMode.DRIVE24 ->
                    Drive24ModeViewModel(
                        quantityUpdateUseCase = quantityUpdateUseCase,
                        deliveryMethod = it,
                        chooseDeliveryUseCase = chooseDeliveryUseCase,
                        resources = resources,
                        viewModelScope = viewModelScope,
                    )
                else -> DeliveryModeViewModel(it, chooseDeliveryUseCase, resources, viewModelScope)
            }
        }
        deliveryModes.forEach {
            it.singleEvent.map(::handleDeliveryModeSingleEvent).launchIn(viewModelScope)
        }
    }

    private suspend fun handleDeliveryModeSingleEvent(event: SingleEvent) {
        when (event) {
            is SingleEvent.BackToCart -> _singleEvent.emit(event)
            is SingleEvent.CreateShippingAddress -> {
                errorToFix = event.error
                _singleEvent.emit(event)
            }
            is SingleEvent.ReloadDeliveries -> {
                errorToFix = event.error
                refreshDeliveries()
            }
            is SingleEvent.SelectShippingAddress -> {
                errorToFix = event.error
                _singleEvent.emit(event)
            }
            is SingleEvent.ToastError -> _singleEvent.emit(event)
            is SingleEvent.ToastPositive -> _singleEvent.emit(event)
            is SingleEvent.GoTo -> _singleEvent.emit(event)
        }
    }

    private suspend fun checkErrorFixed() {
        when (errorToFix?.error) {
            is DeliveryMethod.Error.NoShippingAddress,
            is DeliveryMethod.Error.ShippingAddressNotServed,
            is DeliveryMethod.Error.AddressNeedsRectification,
            -> {
                chooseDeliveryUseCase.getMethod(Store.AccessMode.SHIPPING)?.let {
                    if (it.error == null) {
                        _singleEvent.emit(SingleEvent.ToastPositive(R.string.delivery_mode_shipping_fixed_message))
                    }
                }
            }
            is DeliveryMethod.Error.AuthorizedPaymentTypes,
            is DeliveryMethod.Error.Full,
            is DeliveryMethod.Error.MinimumOrderAmount,
            is DeliveryMethod.Error.Unavailable,
            is DeliveryMethod.Error.VolumeConflict,
            is DeliveryMethod.Error.CumbersomeProducts,
            -> {
                chooseDeliveryUseCase.getMethod(Store.AccessMode.DRIVE24)?.let {
                    if (it.error == null) {
                        _singleEvent.emit(SingleEvent.ToastPositive(R.string.delivery_mode_drive24_fixed_message))
                    }
                }
            }
            null -> {}
        }
        errorToFix = null
    }
}

@Suppress("LongParameterList")
class ChooseDeliveryModeViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val resources: AndroidResources,
    private val tagManager: TagManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChooseDeliveryModeViewModel(
            chooseDeliveryUseCase,
            freeShippingConditionUseCase,
            getDeliveriesUseCase,
            editShippingAddressUseCase,
            quantityUpdateUseCase,
            tagManager,
            resources,
        ) as T
    }
}
