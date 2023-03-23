package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.checkout.delivery.rectifyaddress.RectifyAddressViewModel
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.infoscard.DeliveryModeInfosCardBuilder
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
class ShippingModeViewModel(
    deliveryMethod: DeliveryMethod,
    chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    editShippingAddressUseCase: EditShippingAddressUseCase,
    tagManager: TagManager,
    resources: AndroidResources,
    viewModelScope: CoroutineScope,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : DeliveryModeViewModel(deliveryMethod, chooseDeliveryUseCase, resources, viewModelScope) {

    val rectifyAddressViewModel = RectifyAddressViewModel(
        editShippingAddressesUseCase = editShippingAddressUseCase,
        tagManager = tagManager,
        viewModelScope = viewModelScope
    )

    init {
        viewModelScope.launch(backgroundDispatcher) { asynchronousInit() }

        rectifyAddressViewModel.singleEvent.map { event ->
            val error = deliveryMethod.error?.let {
                DeliveryActivity.DeliveryError(
                    accessMode = Store.AccessMode.SHIPPING,
                    error = it
                )
            }

            when (event) {
                RectifyAddressViewModel.SingleEvent.Cancel -> {}
                RectifyAddressViewModel.SingleEvent.Done -> singleEventMutable.emit(
                    ChooseDeliveryModeViewModel.SingleEvent.ReloadDeliveries(error)
                )
                is RectifyAddressViewModel.SingleEvent.EditAddress ->
                    singleEventMutable.emit(
                        ChooseDeliveryModeViewModel.SingleEvent.CreateShippingAddress(
                            address = deliveryMethod.shippingAddress,
                            error = error
                        )
                    )
                is RectifyAddressViewModel.SingleEvent.ShowError ->
                    ChooseDeliveryModeViewModel.SingleEvent.ToastError(event.throwable)
            }
        }.launchIn(viewModelScope)
    }

    override suspend fun asynchronousInit() {
        stateMutable.update {
            it.copy(
                freeLabel = shippingOfferedLabel(),
                infos = DeliveryModeInfosCardBuilder(
                    deliveryMethod = deliveryMethod,
                    chooseDeliveryUseCase = chooseDeliveryUseCase,
                    firstDeliveryOfferedThreshold = freeShippingConditionUseCase
                        .getFirstDeliveryOfferedThresholdAmount()
                ).buildInfos()
            )
        }
    }

    override fun onClickSelect() = viewModelScope.launch {
        val error = deliveryMethod.error
        when (error) {
            is DeliveryMethod.Error.NoShippingAddress -> singleEventMutable.emit(
                ChooseDeliveryModeViewModel.SingleEvent.CreateShippingAddress(
                    error = DeliveryActivity.DeliveryError(Store.AccessMode.SHIPPING, error)
                )
            )
            is DeliveryMethod.Error.ShippingAddressNotServed -> singleEventMutable.emit(
                ChooseDeliveryModeViewModel.SingleEvent.SelectShippingAddress(
                    shippingAddress = deliveryMethod.shippingAddress,
                    error = DeliveryActivity.DeliveryError(Store.AccessMode.SHIPPING, error)
                )
            )
            is DeliveryMethod.Error.AddressNeedsRectification -> {
                deliveryMethod.shippingAddress?.let {
                    rectifyAddressViewModel.startRectifyAddress(
                        invalidAddress = it,
                        suggestions = error.suggestions
                    )
                } ?: run {
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        UnexpectedException("Try to rectify null shippingAddress")
                    )
                }
            }
            else -> super.onClickSelect()
        }
    }

    fun onClickChangeUserAddress() {
        viewModelScope.launch {
            singleEventMutable.emit(
                ChooseDeliveryModeViewModel.SingleEvent.SelectShippingAddress()
            )
        }
    }

    override fun buildDeliveryAddress(): String? {
        return deliveryMethod.shippingAddress?.asOneLine()
    }

    private suspend fun shippingOfferedLabel(): LabelHolder? {
        val remainingAmount = freeShippingConditionUseCase.getThresholdForFreeShipping(deliveryMethod)
        return when {
            remainingAmount == null -> null
            remainingAmount > 0 -> stringRes(
                R.string.delivery_card_shipping_offered_threshold,
                PriceFormatter.format(price = remainingAmount, round = true)
            )
            remainingAmount <= 0 -> stringRes(R.string.delivery_card_shipping_offered)
            else -> null
        }
    }

    override fun buildError(): DeliveryModeErrorUiState? {
        val error = deliveryMethod.error
        return when (error) {
            null -> null
            is DeliveryMethod.Error.NoShippingAddress -> DeliveryModeErrorUiState(
                title = stringRes(R.string.delivery_card_shipping_error_no_address_title),
                message = stringRes(R.string.delivery_card_shipping_error_no_address_message),
                cta = R.string.delivery_card_shipping_error_no_address_cta,
                isBlocking = false,
                isAddressError = false
            )
            is DeliveryMethod.Error.ShippingAddressNotServed -> DeliveryModeErrorUiState(
                title = LabelHolder.StringData(deliveryMethod.shippingAddress?.asOneLine() ?: ""),
                message = stringRes(R.string.delivery_card_shipping_error_not_served_message),
                cta = R.string.delivery_card_shipping_error_not_served_cta,
                isBlocking = false,
                isAddressError = true
            )
            is DeliveryMethod.Error.AddressNeedsRectification -> DeliveryModeErrorUiState(
                title = LabelHolder.StringData(deliveryMethod.shippingAddress?.asOneLine() ?: ""),
                message = stringRes(R.string.delivery_card_shipping_error_rectification_message),
                cta = R.string.delivery_card_shipping_error_rectification_cta,
                isBlocking = false,
                isAddressError = true,
                isAddressRectificationError = true
            )
            else -> super.buildError()
        }
    }
}
