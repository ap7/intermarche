package com.intermarche.moninter.ui.checkout.delivery.rectifyaddress

import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.core.analytics.SCREEN_ADDRESS_RECTIFICATION
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RectifyAddressViewModel(
    private val editShippingAddressesUseCase: EditShippingAddressUseCase,
    private val tagManager: TagManager,
    private val viewModelScope: CoroutineScope,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _state: MutableStateFlow<RectifyAddressUiState?> = MutableStateFlow(null)
    val state: StateFlow<RectifyAddressUiState?> = _state

    sealed class SingleEvent {
        data class EditAddress(val address: UserAddress? = null) : SingleEvent()
        object Done : SingleEvent()
        object Cancel : SingleEvent()
        data class ShowError(val throwable: Throwable) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun startRectifyAddress(
        invalidAddress: UserAddress,
        suggestions: List<AddressAutoComplete>,
    ) = viewModelScope.launch(backgroundDispatcher) {
        if (suggestions.isEmpty()) {
            _singleEvent.emit(SingleEvent.EditAddress(address = invalidAddress))
        } else {
            tagManager.tagScreenView(SCREEN_ADDRESS_RECTIFICATION)
            _state.update {
                RectifyAddressUiState(
                    isLoading = false,
                    invalidAddress = invalidAddress,
                    address = invalidAddress.asOneLine(),
                    supplement = invalidAddress.addressInfo.postBox,
                    suggestions = AutoCompleteAddressViewModel.buildSuggestionsList(suggestions),
                )
            }
        }
    }

    fun onClickExpandSuggestions() {
        _state.update {
            it?.let { s ->
                s.copy(isSuggestionsExpanded = !s.isSuggestionsExpanded)
            }
        }
    }

    fun onSelectSuggestion(suggestion: AddressAutoComplete?) =
        viewModelScope.launch(backgroundDispatcher) {
            when (suggestion) {
                AutoCompleteAddressViewModel.dummyAddressNotFound -> {
                    _state.update {
                        it?.copy(
                            selectedAddress = null,
                            isSuggestionsExpanded = false,
                        )
                    }

                    _singleEvent.emit(
                        SingleEvent.EditAddress(address = _state.value?.invalidAddress),
                    )
                    tagManager.tagAddressNotFound()
                }

                null -> _state.update { it?.copy(selectedAddress = null) }

                else -> if (suggestion.hasManyStreetNumbers()) {
                    _state.update {
                        it?.copy(
                            suggestions = AutoCompleteAddressViewModel.buildSuggestionsList(
                                editShippingAddressesUseCase.expandStreetNumbers(suggestion),
                            ),
                        )
                    }
                } else {
                    _state.update {
                        it?.copy(
                            selectedAddress = suggestion,
                            addressError = false,
                            isSuggestionsExpanded = false,
                        )
                    }

                    editShippingAddressesUseCase.enrichWithSupplements(suggestion)?.let { address ->
                        _state.update { state ->
                            state?.copy(
                                suggestions = state.suggestions?.map { item ->
                                    if (item.first == suggestion) {
                                        address to item.second
                                    } else {
                                        item
                                    }
                                },
                                selectedAddress = address,
                                supplements = address.supplements,
                                supplement = null,
                                isLoading = false,
                                isValid = true,
                            )
                        }
                    }
                }
            }
        }

    fun onSelectSupplement(supplement: String?) {
        _state.update { it?.copy(supplement = supplement) }
    }

    fun onClickCancelRectifyAddress() {
        viewModelScope.launch {
            _singleEvent.emit(SingleEvent.Cancel)
            _state.update { null }
        }
    }

    fun onClickValidateAddress() = viewModelScope.launch(backgroundDispatcher) {
        if (state.value?.selectedAddress == null) {
            _state.update { it?.copy(addressError = true) }
        } else {
            _state.update { it?.copy(isLoading = true) }
            val baseAddress = _state.value?.invalidAddress
            val suggestion = _state.value?.selectedAddress
            if (baseAddress != null && suggestion != null) {
                tagManager.tagValidateAddressRectification()
                editShippingAddressesUseCase.rectifyAddress(
                    invalidAddress = baseAddress,
                    validAddress = suggestion,
                    supplement = _state.value?.supplement,
                ).onSuccess {
                    _singleEvent.emit(SingleEvent.Done)
                }.onFailure {
                    _state.update { it?.copy(isLoading = false) }
                    _singleEvent.emit(SingleEvent.ShowError(it))
                }
            }
        }
    }
}
