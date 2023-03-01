package com.intermarche.moninter.ui.checkout.delivery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isAddressRectificationEnabled
import com.intermarche.moninter.ui.checkout.delivery.rectifyaddress.RectifyAddressViewModel
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("TooManyFunctions")
class DeliverySlotsShippingViewModel(
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val editShippingAddressesUseCase: EditShippingAddressUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    val rectifyAddressViewModel = RectifyAddressViewModel(
        editShippingAddressesUseCase = editShippingAddressesUseCase,
        tagManager = tagManager,
        viewModelScope = viewModelScope
    )

    private val _state: MutableStateFlow<DeliverySlotsShippingUiState> = MutableStateFlow(
        DeliverySlotsShippingUiState()
    )
    val state: StateFlow<DeliverySlotsShippingUiState> = _state

    sealed class SingleEvent {
        data class ChooseAnotherAddress(val activeAddress: UserAddress?) : SingleEvent()
        data class CreateAddress(val address: UserAddress? = null) : SingleEvent()
        object ReloadSlots : SingleEvent()
        data class ShowError(val throwable: Throwable) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent
    private var candidateAddress: CheckoutAddressesUseCase.CandidateShippingAddress? = null
    private var verifyAddressSuggestions: List<AddressAutoComplete>? = null

    init {
        rectifyAddressViewModel.singleEvent.map { event ->
            when (event) {
                is RectifyAddressViewModel.SingleEvent.EditAddress ->
                    _singleEvent.emit(SingleEvent.CreateAddress(event.address))
                is RectifyAddressViewModel.SingleEvent.Done ->
                    _singleEvent.emit(SingleEvent.ReloadSlots)
                is RectifyAddressViewModel.SingleEvent.Cancel -> _state.update {
                    it.copy(type = DeliverySlotsShippingUiState.Type.SHOULD_VERIFY)
                }
                is RectifyAddressViewModel.SingleEvent.ShowError ->
                    _singleEvent.emit(SingleEvent.ShowError(event.throwable))
            }
        }.launchIn(viewModelScope)
    }

    fun getCandidateShippingAddresses() {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update {
                it.copy(
                    type = DeliverySlotsShippingUiState.Type.LOADING,
                    isLoading = true
                )
            }
            checkoutAddressesUseCase.fetchCandidatesShippingAddresses().onSuccess { candidate ->
                candidateAddress = candidate
                when (candidate) {
                    is CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress ->
                        manageActiveAddress(candidate)

                    is CheckoutAddressesUseCase.CandidateShippingAddress.OtherShippingAddress ->
                        showSelectOtherShippingAddress(candidate)

                    is CheckoutAddressesUseCase.CandidateShippingAddress.BillingAddress ->
                        showConvertBillingAddress(candidate)
                    is CheckoutAddressesUseCase.CandidateShippingAddress.None ->
                        showCreateAddress()
                }
            }.onFailure { throwable ->
                _state.update {
                    it.copy(
                        type = DeliverySlotsShippingUiState.Type.EMPTY_STATE,
                        isLoading = false,
                        emptyStateModel = EmptyStateModel(
                            errorThrowable = throwable,
                            secondaryActionLabelRes = R.string.retry,
                            secondaryAction = ::getCandidateShippingAddresses
                        )
                    )
                }
            }
        }
    }

    private fun showSelectOtherShippingAddress(
        candidate: CheckoutAddressesUseCase.CandidateShippingAddress.OtherShippingAddress
    ) {
        tagManager.sendAddressNotServedOnCheckoutSlots()
        _state.update {
            it.copy(
                type = DeliverySlotsShippingUiState.Type.EMPTY_STATE,
                isLoading = false,
                emptyStateModel = EmptyStateModel(
                    titleRes = R.string.delivery_shipping_address_principal_not_served,
                    imageRef = R.drawable.img_shipping,
                    primaryActionLabelRes = R.string.delivery_shipping_address_choose_other,
                    primaryAction = { emitSingleEvent(SingleEvent.ChooseAnotherAddress(candidate.activeAddress)) }
                )
            )
        }
    }

    private fun showConvertBillingAddress(
        candidate: CheckoutAddressesUseCase.CandidateShippingAddress.BillingAddress
    ) {
        _state.update {
            it.copy(
                type = DeliverySlotsShippingUiState.Type.EMPTY_STATE,
                isLoading = false,
                emptyStateModel = EmptyStateModel(
                    titleRes = R.string.delivery_shipping_address_convert_billing_address_title,
                    imageRef = R.drawable.img_shipping,
                    descRes = R.string.delivery_shipping_address_convert_billing_address_body,
                    primaryActionLabelRes = R.string.delivery_shipping_address_convert_billing_address_action,
                    primaryAction = {
                        emitSingleEvent(
                            SingleEvent.CreateAddress(
                                candidate.billingAddress
                            )
                        )
                    },
                    secondaryActionLabelRes = R.string.delivery_shipping_address_add_address,
                    secondaryAction = { emitSingleEvent(SingleEvent.CreateAddress()) }
                )
            )
        }
    }

    private fun showCreateAddress() {
        tagManager.sendNoDeliveryAddressOnCheckoutSlots()
        _state.update {
            it.copy(
                type = DeliverySlotsShippingUiState.Type.EMPTY_STATE,
                isLoading = false,
                emptyStateModel = EmptyStateModel(
                    titleRes = R.string.delivery_shipping_address_no_delivered_address_state,
                    imageRef = R.drawable.img_shipping,
                    primaryActionLabelRes = R.string.delivery_shipping_address_add_address,
                    primaryAction = { emitSingleEvent(SingleEvent.CreateAddress()) }
                )
            )
        }
    }

    private suspend fun manageActiveAddress(
        candidate: CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress
    ) {
        if (isAddressRectificationEnabled() &&
            !candidate.userAddress.addressInfo.isValid
        ) {
            val address = candidate.userAddress

            editShippingAddressesUseCase.addressAutoComplete(address.asAutocompleteInput())
                .onSuccess { suggestions ->
                    verifyAddressSuggestions = suggestions
                    _state.update {
                        it.copy(
                            type = DeliverySlotsShippingUiState.Type.SHOULD_VERIFY,
                            address = address.asOneLine(),
                            isLoading = false,
                        )
                    }
                }
                .onFailure { showAddressValid(address) }
        } else {
            showAddressValid(candidate.userAddress)
        }
    }

    private fun showAddressValid(address: UserAddress) {
        checkoutAddressesUseCase.pickedShippingAddress = address
        _state.update {
            it.copy(
                type = DeliverySlotsShippingUiState.Type.OK,
                isLoading = false,
            )
        }
    }

    fun onClickVerifyAddress() {
        val invalidAddress = (
            candidateAddress as? CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress
            )?.userAddress
        val suggestions = verifyAddressSuggestions
        if (invalidAddress != null && suggestions != null) {
            rectifyAddressViewModel.startRectifyAddress(invalidAddress, suggestions)
            _state.update {
                it.copy(
                    type = DeliverySlotsShippingUiState.Type.VERIFY,
                    isLoading = false,
                )
            }
        }
    }

    private fun emitSingleEvent(event: SingleEvent) = viewModelScope.launch {
        _singleEvent.emit(event)
    }
}

class DeliverySlotsShippingViewModelFactory(
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val editShippingAddressesUseCase: EditShippingAddressUseCase,
    private val tagManager: TagManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DeliverySlotsShippingViewModel(
            checkoutAddressesUseCase,
            editShippingAddressesUseCase,
            tagManager
        ) as T
    }
}
