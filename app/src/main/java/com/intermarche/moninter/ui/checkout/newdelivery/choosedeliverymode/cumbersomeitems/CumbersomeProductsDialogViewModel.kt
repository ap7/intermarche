package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CumbersomeProductsDialogViewModel(
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val viewModelScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _state = MutableStateFlow(CumbersomeProductsUiState())
    val state: StateFlow<CumbersomeProductsUiState> = _state

    sealed class SingleEvent {
        object Done : SingleEvent()
        data class ShowError(val throwable: Throwable) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun setCumbersomeProducts(error: DeliveryMethod.Error.CumbersomeProducts) {
        _state.update {
            it.copy(
                items = error.items,
                title = quantityStringRes(
                    R.plurals.delivery_card_drive24_error_cumbersome_dialog_title,
                    error.items.size,
                    error.items.size,
                ),
                message = quantityStringRes(
                    R.plurals.delivery_card_drive24_error_cumbersome_dialog_message,
                    error.items.size,
                ),
                ctaLabel = quantityStringRes(
                    R.plurals.delivery_card_drive24_error_cumbersome_dialog_cta,
                    error.items.size,
                ),
            )
        }
    }

    fun showDialog() {
        _state.update { it.copy(showDialog = true) }
    }

    fun onClickDeleteItems() = viewModelScope.launch(backgroundDispatcher) {
        quantityUpdateUseCase.addAllToCart(state.value.items.map { it.product to -it.quantityIncrementCount })
        _singleEvent.emit(SingleEvent.Done)
    }

    fun onClickCancel() {
        _state.update { it.copy(showDialog = false) }
    }
}
