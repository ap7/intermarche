package com.intermarche.moninter.ui.account.management.address

import androidx.annotation.Keep
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.EditShippingAddressUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddressFreeEntryViewModel(
    private val editShippingAddressUseCase: EditShippingAddressUseCase,
    private val done: (AddressAutoComplete) -> Unit,
    private val retrieveLocation: (AddressAutoComplete) -> Unit,
    private val scope: AddressFreeEntryScope,
    private val viewModelScope: CoroutineScope,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _state: MutableStateFlow<AddressFreeEntryUiState?> = MutableStateFlow(null)
    val state: StateFlow<AddressFreeEntryUiState?> = _state

    fun show() {
        _state.update { AddressFreeEntryUiState(isFromCheckout = scope == AddressFreeEntryScope.CHECKOUT) }
    }

    fun close() {
        _state.update { null }
    }

    fun onChangeMainAddress(mainAddress: String) {
        _state.update {
            it?.copy(
                addressLine = mainAddress,
                errorAddressLine = false,
            )
        }
    }

    fun onChangeZipcode(zipcode: String) = viewModelScope.launch {
        _state.update {
            it?.copy(
                postalCode = zipcode,
                cityOptions = emptyList(),
                city = null,
                errorPostalCode = false,
            )
        }
    }

    fun onToggleCityOptions() {
        if (_state.value?.cityOptionsExpanded ?: false) {
            _state.update { it?.copy(cityOptionsExpanded = false) }
        } else {
            viewModelScope.launch(backgroundDispatcher) {
                state.value?.postalCode?.let { zipcode ->
                    editShippingAddressUseCase.citiesForZipCode(zipcode).let { cities ->
                        _state.update {
                            it?.copy(
                                cityOptionsExpanded = true,
                                cityOptions = cities.map { city -> city to LabelHolder.StringData(city) },
                                city = null,
                                errorCity = false,
                            )
                        }
                    }
                }
            }
        }
    }

    fun onSelectCity(city: String) {
        _state.update {
            it?.copy(
                city = city,
                cityOptionsExpanded = false,
                errorCity = false,
            )
        }
    }

    fun onClickValidate() {
        state.value?.let {
            it.copy(
                errorAddressLine = it.addressLine.isBlank(),
                errorPostalCode = it.postalCode.isBlank(),
                errorCity = it.city == null,
            )
        }?.let { newState ->
            if (
                !newState.errorAddressLine &&
                !newState.errorPostalCode &&
                newState.city != null
            ) {
                handleFreeEntryState()
            } else {
                _state.update { newState }
            }
        }
    }

    private fun handleFreeEntryState() {
        _state.value?.let {
            // Free Entry Address location retrieved or not needed
            if (it.isLocationSet || !it.isFromCheckout || !FeatureFlippingConfig.isCourbeIsoEnabled()) {
                done(
                    AddressAutoComplete(
                        streetName = it.addressLine,
                        postalCode = it.postalCode,
                        city = it.city.orEmpty(),
                        isFreeEntry = true,
                    ),
                )
                close()
            } else {
                // We need to retrieve geolocation for free entry addresses
                retrieveLocation(
                    AddressAutoComplete(
                        streetName = it.addressLine,
                        postalCode = it.postalCode,
                        city = it.city.orEmpty(),
                    ),
                )
            }
        }
    }

    fun onLocationRetrieved(latitude: String, longitude: String) {
        _state.update { it?.copy(isLocationSet = true, hasLocationRetrieveError = false) }
        _state.value?.let {
            done(
                AddressAutoComplete(
                    streetName = it.addressLine,
                    postalCode = it.postalCode,
                    city = it.city.orEmpty(),
                    isFreeEntry = true,
                    latitude = latitude.toDoubleOrNull(),
                    longitude = longitude.toDoubleOrNull(),
                ),
            )
        }
        close()
    }

    fun onLocationRetrieveError() {
        _state.update { it?.copy(hasLocationRetrieveError = true, isLocationSet = false) }
    }
}

@Keep
enum class AddressFreeEntryScope {
    CHECKOUT,
    ACCOUNT,
}
