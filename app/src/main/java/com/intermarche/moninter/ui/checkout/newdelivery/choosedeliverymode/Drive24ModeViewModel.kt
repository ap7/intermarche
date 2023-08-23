package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.cumbersomeitems.CumbersomeProductsDialogViewModel
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
class Drive24ModeViewModel(
    quantityUpdateUseCase: QuantityUpdateUseCase,
    deliveryMethod: DeliveryMethod,
    chooseDeliveryUseCase: ChooseDeliveryUseCase,
    resources: AndroidResources,
    viewModelScope: CoroutineScope,
) : DeliveryModeViewModel(deliveryMethod, chooseDeliveryUseCase, resources, viewModelScope) {
    val cumbersomeProductsDialogViewModel = CumbersomeProductsDialogViewModel(
        quantityUpdateUseCase = quantityUpdateUseCase,
        viewModelScope = viewModelScope,
    )

    init {
        cumbersomeProductsDialogViewModel.singleEvent.map { event ->
            val error = deliveryMethod.error?.let {
                DeliveryActivity.DeliveryError(
                    accessMode = Store.AccessMode.DRIVE24,
                    error = it,
                )
            }

            when (event) {
                is CumbersomeProductsDialogViewModel.SingleEvent.Done -> singleEventMutable.emit(
                    ChooseDeliveryModeViewModel.SingleEvent.ReloadDeliveries(error),
                )
                is CumbersomeProductsDialogViewModel.SingleEvent.ShowError ->
                    ChooseDeliveryModeViewModel.SingleEvent.ToastError(event.throwable)
            }
        }.launchIn(viewModelScope)
    }

    override fun onClickSelect() = viewModelScope.launch {
        val error = deliveryMethod.error
        when (error) {
            is DeliveryMethod.Error.CumbersomeProducts -> {
                cumbersomeProductsDialogViewModel.setCumbersomeProducts(error)
                cumbersomeProductsDialogViewModel.showDialog()
            }
            else -> super.onClickSelect()
        }
    }

    override fun buildError(): DeliveryModeErrorUiState? {
        val error = deliveryMethod.error
        return when (error) {
            is DeliveryMethod.Error.CumbersomeProducts ->
                buildCumbersomeProductsError(error)
            else -> super.buildError()
        }
    }

    private fun buildCumbersomeProductsError(
        error: DeliveryMethod.Error.CumbersomeProducts,
    ): DeliveryModeErrorUiState {
        val items = error.items
        return DeliveryModeErrorUiState(
            title = quantityStringRes(
                R.plurals.delivery_card_drive24_error_cumbersome_title,
                items.size,
                items.size,
            ),
            message = stringRes(R.string.delivery_card_drive24_error_cumbersome_message),
            cta = if (items.size == 1) {
                R.string.delivery_card_drive24_error_cumbersome_cta
            } else {
                R.string.delivery_card_drive24_error_cumbersomes_cta
            },
            isBlocking = false,
        )
    }
}
