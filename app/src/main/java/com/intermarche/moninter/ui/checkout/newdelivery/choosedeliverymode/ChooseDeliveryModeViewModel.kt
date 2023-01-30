package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.store.Store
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

class ChooseDeliveryModeViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    sealed class SingleEvent {
        data class BackToCart(
            val error: DeliveryActivity.DeliveryError? = null,
            val reloadDeliveries: Boolean = false
        ) : SingleEvent()
        data class SelectShippingAddress(val shippingAddress: UserAddress? = null) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _state = MutableStateFlow(ChooseDeliveryModeUiState(isLoading = true))
    val state = _state.asStateFlow()

    var deliveryModes: List<DeliveryModeViewModel> = emptyList()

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
                _state.update { it.copy(isLoading = false) }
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
                            )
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
                        checkoutAddressesUseCase = checkoutAddressesUseCase,
                        freeShippingConditionUseCase = freeShippingConditionUseCase,
                        viewModelScope = viewModelScope
                    )
                else -> DeliveryModeViewModel(it, chooseDeliveryUseCase, viewModelScope)
            }
        }
        deliveryModes.forEach {
            it.singleEvent.map { event -> _singleEvent.emit(event) }.launchIn(viewModelScope)
        }
    }
}

class ChooseDeliveryModeViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    private val getDeliveriesUseCase: GetDeliveriesUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChooseDeliveryModeViewModel(
            chooseDeliveryUseCase,
            checkoutAddressesUseCase,
            freeShippingConditionUseCase,
            getDeliveriesUseCase
        ) as T
    }
}
