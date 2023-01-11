package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class ChooseDeliveryModeViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
) : ViewModel() {

    sealed class SingleEvent {
        object BackToCart : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    // Move to "State" if retryStepOne
    val deliveryModes = chooseDeliveryUseCase.sortedDeliveryMethods.map {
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

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.BackToCart)
    }
}

class ChooseDeliveryModeViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChooseDeliveryModeViewModel(
            chooseDeliveryUseCase,
            checkoutAddressesUseCase,
            freeShippingConditionUseCase
        ) as T
    }
}
