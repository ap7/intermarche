package com.intermarche.moninter.ui.account.management.address

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.EditShippingAddressUseCase
import com.intermarche.moninter.domain.account.Floor
import com.intermarche.moninter.domain.account.UserAddress
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("TooManyFunctions")
@OptIn(InternalCoroutinesApi::class)
class EditShippingAddressViewModel(
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val floorOptions = listOf(
        null to R.string.account_address_edit_floor,
        Floor.GROUND to R.string.ground_floor,
        Floor.FLOOR_1 to R.string.floor_1,
        Floor.FLOOR_2 to R.string.floor_2,
        Floor.FLOOR_3 to R.string.floor_3,
        Floor.FLOOR_4 to R.string.floor_4,
        Floor.FLOOR_5 to R.string.floor_5,
        Floor.FLOOR_6 to R.string.floor_6,
        Floor.FLOOR_7 to R.string.floor_7,
        Floor.FLOOR_8 to R.string.floor_8,
        Floor.FLOOR_9 to R.string.floor_9,
        Floor.FLOOR_10_PLUS to R.string.floor_10,
    )

    private val _state: MutableStateFlow<EditShippingAddressUiState> = MutableStateFlow(
        EditShippingAddressUiState(
            country = editShippingAddressUseCase.country.label,
            floorOptions = floorOptions,
        )
    )
    val state: StateFlow<EditShippingAddressUiState> = _state

    sealed class SingleEvent {
        data class Finish(val result: Int? = null) : SingleEvent()
        data class ShowError(val throwable: Throwable) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun setInitialState(initialAddress: UserAddress?, isActiveAddress: Boolean) {
        initialAddress?.apply {
            _state.update {
                it.copy(
                    id = id,
                    isActiveAddress = isActiveAddress || initialAddress.isMainAddress,
                    label = label,
                    selectedAddress = if (addressInfo.isValid) AddressAutoComplete(
                        label = "${addressInfo.mainAddress} ${addressInfo.zipCode} ${addressInfo.cityName}",
                        postalCode = addressInfo.zipCode,
                        city = addressInfo.cityName,
                        streetNumber = "",
                        streetName = addressInfo.mainAddress ?: "",
                        country = addressInfo.country.code,
                        streetId = "",
                        longitude = null,
                        latitude = null,
                        checksum = "",
                    ) else null,
                    address = "${addressInfo.mainAddress}\n${addressInfo.zipCode} ${addressInfo.cityName}",
                    addressInput =
                    "${addressInfo.mainAddress} ${addressInfo.zipCode} ${addressInfo.cityName}",
                    supplement = addressInfo.postBox,
                    isFlat = addressInfo.isFlat,
                    hasElevator = addressInfo.hasElevator,
                    floorSelectedOption = addressInfo.floor,
                    digiCode = addressInfo.digiCode,
                    comment = addressInfo.adviceForDeliveryMan,
                    needRectification = !addressInfo.isValid,
                    isMainAddress = isActiveAddress || initialAddress.isMainAddress,
                    addressMainErrorMessage = if (!addressInfo.isValid)
                        R.string.account_address_edit_need_rectification else null
                )
            }
        } ?: run {
            _state.update {
                it.copy(
                    isActiveAddress = isActiveAddress,
                    isMainAddress = isActiveAddress
                )
            }
        }
    }

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.Finish())
    }

    fun onChangeLabel(input: String) {
        _state.update {
            it.copy(
                label = input,
                labelError = it.labelError && input.isBlank()
            )
        }
    }

    private val addressInputFlow = MutableSharedFlow<String>()
    init {
        viewModelScope.launch(backgroundDispatcher) {
            val (suggestionsFlow, isLoadingFlow) = editShippingAddressUseCase
                .autoCompleteAddressFlow(addressInputFlow)

            launch {
                isLoadingFlow.collect(
                    FlowCollector { isLoading -> _state.update { it.copy(isLoadingSuggestions = isLoading) } }
                )
            }

            launch {
                suggestionsFlow.collect(
                    FlowCollector { result ->
                        result.onSuccess { suggestions ->
                            val list: List<Pair<AddressAutoComplete?, Any>> = suggestions.map {
                                it to it.asTwoLines()
                            } + Pair(null, R.string.account_address_edit_no_address)

                            _state.update {
                                it.copy(
                                    suggestions = list,
                                    errorAutocompleteAddress = null
                                )
                            }
                        }.onFailure {
                            _state.update {
                                it.copy(
                                    errorAutocompleteAddress = AddressAutoComplete(
                                        streetName = it.addressInput
                                    )
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    fun onClickAddressInput() {
        _state.update {
            it.copy(
                suggestions = emptyList()
            )
        }
        onAddressChanged(_state.value.addressInput)
    }

    fun onClickCloseSuggestions() {
        _state.update { it.copy(suggestions = null) }
    }

    fun onAddressChanged(input: String) = viewModelScope.launch {
        _state.update {
            it.copy(
                addressInput = input,
                address = input,
                selectedAddress = if (it.addressInput != input) null else it.selectedAddress,
            )
        }

        addressInputFlow.emit(input)
    }

    fun onChangeAutocompleteErrorMainAddress(mainAddress: String) {
        _state.value.errorAutocompleteAddress?.apply {
            _state.update { it.copy(errorAutocompleteAddress = copy(streetName = mainAddress)) }
        }
    }

    fun onChangeAutocompleteErrorZipcode(zipCode: String) {
        _state.value.errorAutocompleteAddress?.apply {
            _state.update { it.copy(errorAutocompleteAddress = copy(postalCode = zipCode)) }
        }
    }

    fun onChangeAutocompleteErrorCity(city: String) {
        _state.value.errorAutocompleteAddress?.apply {
            _state.update { it.copy(errorAutocompleteAddress = copy(city = city)) }
        }
    }

    fun onSelectSuggestion(suggestion: AddressAutoComplete?) =
        viewModelScope.launch(backgroundDispatcher) {

            if (suggestion == null) {
                _state.update { it.copy(showAddressNotFoundPopup = true) }
            } else {
                _state.update {
                    it.copy(
                        addressMainErrorMessage = null,
                        errorAutocompleteAddress = null,
                        address = suggestion.asTwoLines(),
                        addressInput = suggestion.label,
                        selectedAddress = suggestion,
                        suggestions = null,
                        needRectification = false

                    )
                }

                _state.update {
                    it.copy(
                        supplements = editShippingAddressUseCase.addressSupplements(suggestion),
                        supplement = null,
                    )
                }
            }
        }

    fun onDismissAddressNotFoundPopup() {
        _state.update { it.copy(showAddressNotFoundPopup = false) }
    }

    fun onSelectSupplement(supplement: String?) {
        _state.update {
            it.copy(
                supplement = supplement,
            )
        }
    }

    fun onSelectIsFlat(isFlat: Boolean) {
        _state.update {
            it.copy(
                isFlat = isFlat,
                isFlatError = false
            )
        }
    }

    fun onSelectHasElevator(hasElevator: Boolean) {
        _state.update { it.copy(hasElevator = hasElevator) }
    }

    fun onSelectFloorOption(option: Floor?) {
        _state.update {
            it.copy(
                floorSelectedOption = option,
                floorError = it.floorError && option == null && it.isFlat == true
            )
        }
    }

    fun onChangeDigiCode(input: String) {
        _state.update { it.copy(digiCode = input) }
    }

    fun onChangeComment(input: String) {
        _state.update { it.copy(comment = input) }
    }

    fun onSelectIsMainAddress(isMain: Boolean) {
        _state.update { it.copy(isMainAddress = isMain) }
    }

    @Suppress("ComplexCondition")
    fun onValidate() = viewModelScope.launch(backgroundDispatcher) {
        _state.value.apply {
            if (validateForm(this) &&
                selectedAddress != null && isFlat != null &&
                !isLoading
            ) {
                _state.update { it.copy(isLoading = true) }
                editShippingAddressUseCase.saveAddress(
                    id = id,
                    label = label,
                    address = selectedAddress,
                    supplement = supplement,
                    isFlat = isFlat,
                    hasElevator = hasElevator,
                    floor = floorSelectedOption,
                    digiCode = digiCode,
                    adviceForDeliveryMan = comment,
                    isMainAddress = isActiveAddress || isMainAddress
                ).onFailure {
                    _singleEvent.emit(SingleEvent.ShowError(it))
                    _state.update { it.copy(isLoading = false) }
                }.onSuccess {
                    tagManager.sendSavedShippingAddress()
                    _singleEvent.emit(SingleEvent.Finish(Activity.RESULT_OK))
                }
            }
        }
    }

    fun onDelete() = viewModelScope.launch(backgroundDispatcher) {
        _state.value.id?.let {
            editShippingAddressUseCase.deleteAddress(it)
                .onFailure {
                    _singleEvent.emit(SingleEvent.ShowError(it))
                    _state.update { it.copy(isLoading = false) }
                }.onSuccess {
                    tagManager.sendDeleteShippingAddress()
                    _singleEvent.emit(SingleEvent.Finish(Activity.RESULT_OK))
                }
        }
    }

    @Suppress("ComplexMethod")
    private fun validateForm(newState: EditShippingAddressUiState): Boolean {
        newState.apply {
            _state.update {
                copy(
                    labelError = label.isBlank() || label.length > labelMaxLength,

                    addressMainErrorMessage = when {
                        selectedAddress == null -> R.string.account_address_edit_need_rectification
                        needRectification -> R.string.account_address_edit_need_rectification
                        address.isBlank() -> R.string.signup_error_field_required
                        else -> null
                    },

                    isFlatError = isFlat == null,
                    floorError = (floorSelectedOption == null && isFlat == true),
                )
            }
        }

        _state.value.apply {
            return !labelError &&
                addressMainErrorMessage == null &&
                !isFlatError &&
                !floorError &&
                comment?.length ?: 0 <= commentMaxLength
        }
    }
}

class EditShippingAddressViewModelFactory(
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val tagManager: TagManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EditShippingAddressViewModel(editShippingAddressUseCase, tagManager) as T
    }
}
