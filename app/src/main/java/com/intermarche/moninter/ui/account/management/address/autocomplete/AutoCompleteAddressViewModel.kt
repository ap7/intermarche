package com.intermarche.moninter.ui.account.management.address.autocomplete

import android.app.Activity
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.ui.account.management.address.AddressFreeEntryScope
import com.intermarche.moninter.ui.account.management.address.AddressFreeEntryViewModel
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressActivity.Companion.INPUT_ADDRESS_KEY
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressActivity.Companion.IS_FROM_CHECKOUT
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AutoCompleteAddressViewModel(
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    scope: AddressFreeEntryScope,
    val courbeIsoUrl: String,
    val addressInputString: String? = null,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AutoCompleteUiState())
    val uiState: StateFlow<AutoCompleteUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<Events>()
    val uiEvent: SharedFlow<Events> = _uiEvent

    private val addressInputFlow = MutableSharedFlow<String>()

    private var autoCompleteJob: Job? = null

    val addressFreeEntryViewModel by lazy {
        AddressFreeEntryViewModel(
            editShippingAddressUseCase = editShippingAddressUseCase,
            done = ::onSelectSuggestion,
            viewModelScope = viewModelScope,
            scope = scope,
            retrieveLocation = ::retrieveLocation,
        )
    }

    companion object {
        val dummyAddressNotFound = AddressAutoComplete(
            postalCode = "",
            city = "",
            streetNumber = "",
            streetName = "",
            country = "",
            streetId = "",
            longitude = null,
            latitude = null,
            checksum = "",
        )

        fun buildSuggestionsList(
            suggestions: List<AddressAutoComplete>,
        ): List<Pair<AddressAutoComplete, LabelHolder>> {
            return suggestions.map {
                it to LabelHolder.StringData(it.asSuggestionTwoLines())
            } + Pair(dummyAddressNotFound, stringRes(R.string.account_address_edit_no_address))
        }
    }

    init {
        startAutoComplete()
    }

    fun onClickBack() = viewModelScope.launch(backgroundDispatcher) {
        _uiEvent.emit(Events.Finish(Activity.RESULT_CANCELED))
    }

    @Suppress("TooGenericExceptionCaught")
    private fun startAutoComplete() {
        autoCompleteJob = viewModelScope.launch(backgroundDispatcher) {
            val (suggestionsFlow, isLoadingFlow) = editShippingAddressUseCase
                .autoCompleteAddressFlow(addressInputFlow)

            launch {
                isLoadingFlow.collect { isLoading ->
                    _uiState.update {
                        it.copy(isLoadingSuggestions = isLoading)
                    }
                }
            }

            launch { suggestionsFlow.collect(::setSuggestions) }

            _uiState.update { it.copy(suggestions = emptyList()) }
            onAddressChanged(addressInputString ?: _uiState.value.addressInput)
        }
    }

    private fun setSuggestions(suggestions: List<AddressAutoComplete>) {
        _uiState.update {
            it.copy(
                suggestions = buildSuggestionsList(suggestions),
            )
        }
    }

    private fun stopAutoCompleteJob() {
        autoCompleteJob?.cancel()
        autoCompleteJob = null
        _uiState.update { it.copy(suggestions = buildSuggestionsList(emptyList())) }
    }

    fun onClickCloseSuggestions() {
        viewModelScope.launch(backgroundDispatcher) {
            stopAutoCompleteJob()
            addressFreeEntryViewModel.close()
            _uiEvent.emit(Events.Finish(Activity.RESULT_CANCELED))
        }
    }

    fun onAddressChanged(input: String) = viewModelScope.launch {
        _uiState.update {
            it.copy(
                addressInput = input,
                address = input,
                selectedAddress = if (it.addressInput != input) null else it.selectedAddress,
            )
        }

        addressInputFlow.emit(input)
    }

    private fun retrieveLocation(suggestion: AddressAutoComplete) =
        viewModelScope.launch(backgroundDispatcher) {
            _uiEvent.emit(
                Events.RetrieveLocation(
                    suggestion.streetName,
                    suggestion.postalCode,
                    suggestion.city,
                ),
            )
        }

    fun onSelectSuggestion(suggestion: AddressAutoComplete) =
        viewModelScope.launch(backgroundDispatcher) {
            if (suggestion == dummyAddressNotFound) {
                _uiState.update {
                    it.copy(
                        addressNotFoundError = DialogUIState(
                            titleRes = R.string.account_address_edit_address_not_found_title,
                            messageRes = R.string.account_address_edit_address_not_found_message,
                            primaryActionLabelRes =
                            R.string.account_address_edit_address_not_found_cta,
                            primaryAction = ::onClickAddressFreeEntry,
                            secondaryActionLabelRes = R.string.cancel,
                            secondaryAction = ::onDismissAddressNotFoundPopup,
                            onDismissRequest = ::onDismissAddressNotFoundPopup,
                        ),
                    )
                }
            } else if (suggestion.hasManyStreetNumbers()) {
                setSuggestions(editShippingAddressUseCase.expandStreetNumbers(suggestion))
            } else {
                stopAutoCompleteJob()
                _uiState.update {
                    it.copy(
                        address = suggestion.asTwoLines(),
                        addressInput = suggestion.asOneLine(),
                        selectedAddress = suggestion,
                        suggestions = buildSuggestionsList(emptyList()),
                        needRectification = false,
                    )
                }

                editShippingAddressUseCase.enrichWithSupplements(suggestion)?.let { address ->
                    _uiState.update {
                        it.copy(
                            selectedAddress = address,
                            supplements = address.supplements,
                            supplement = null,
                        )
                    }
                }
                _uiEvent.emit(Events.Finish(Activity.RESULT_OK))
            }
        }

    private fun onClickAddressFreeEntry() {
        _uiState.update { it.copy(addressNotFoundError = null) }
        addressFreeEntryViewModel.show()
    }

    private fun onDismissAddressNotFoundPopup() {
        _uiState.update { it.copy(addressNotFoundError = null) }
    }
}

private fun AddressAutoComplete.asSuggestionTwoLines() =
    "$line3\n$postalCode $city ${if (locality.isNullOrBlank()) "" else "($locality)"}"

class AutoCompleteViewModelFactory(
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val courbeIsoUrl: String,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val isFromCheckout = extras[DEFAULT_ARGS_KEY]?.getBoolean(
            IS_FROM_CHECKOUT, false,
        ) ?: false
        val inputAddress = extras[DEFAULT_ARGS_KEY]?.getString(
            INPUT_ADDRESS_KEY,
        )
        return AutoCompleteAddressViewModel(
            editShippingAddressUseCase = editShippingAddressUseCase,
            scope = if (isFromCheckout) {
                AddressFreeEntryScope.CHECKOUT
            } else {
                AddressFreeEntryScope.ACCOUNT
            },
            courbeIsoUrl = courbeIsoUrl,
            addressInputString = inputAddress,
        ) as T
    }
}
