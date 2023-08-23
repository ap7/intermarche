package com.intermarche.moninter.ui.account.management.address

import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.Floor
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class EditShippingAddressUiState(
    val id: Int? = null,
    val isActiveAddress: Boolean = false,
    val label: String = "",
    val labelMaxLength: Int = 100,
    val labelError: Boolean = false,
    val address: String = "",
    val addressMainErrorMessage: Int? = null,
    val addressInput: String = "",
    val selectedAddress: AddressAutoComplete? = null,
    val country: String = "",
    val supplements: List<String> = emptyList(),
    val supplement: String? = null,
    val isFlat: Boolean? = null,
    val isFlatError: Boolean = false,
    val hasElevator: Boolean = false,
    val floorOptions: List<Pair<Floor?, LabelHolder>> = emptyList(),
    val floorSelectedOption: Floor? = null,
    val floorError: Boolean = false,
    val digiCode: String? = null,
    val comment: String? = null,
    val commentMaxLength: Int = 80,
    val suggestions: List<Pair<AddressAutoComplete, LabelHolder>>? = null,
    val isLoadingSuggestions: Boolean = false,
    val isMainAddress: Boolean = false,
    val checksum: String? = null,
    val needRectification: Boolean = false,
    val isLoading: Boolean = false,
    val addressNotFoundError: DialogUIState? = null,
) {
    val showSearchView get() = suggestions != null
}

data class AddressFreeEntryUiState(
    val addressLine: String = "",
    val errorAddressLine: Boolean = false,
    val postalCode: String = "",
    val errorPostalCode: Boolean = false,
    val cityOptions: List<Pair<String, LabelHolder>> = emptyList(),
    val cityOptionsExpanded: Boolean = false,
    val city: String? = null,
    val errorCity: Boolean = false,
    val isLocationSet: Boolean = false,
    val isFromCheckout: Boolean = false,
    val hasLocationRetrieveError: Boolean = false,
)
