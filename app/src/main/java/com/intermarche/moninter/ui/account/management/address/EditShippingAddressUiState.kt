package com.intermarche.moninter.ui.account.management.address

import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.Floor

data class EditShippingAddressUiState(
    val id: Int? = null,
    val isActiveAddress: Boolean = false,
    val label: String = "",
    val labelMaxLength: Int = 100,
    val labelError: Boolean = false,
    val address: String = "",
    val addressMainErrorMessage: Any? = null,
    val addressInput: String = "",
    val selectedAddress: AddressAutoComplete? = null,
    val country: String = "",
    val supplements: List<String> = emptyList<String>(),
    val supplement: String? = null,
    val isFlat: Boolean? = null,
    val isFlatError: Boolean = false,
    val hasElevator: Boolean = false,
    val floorOptions: List<Pair<Floor?, Int>> = emptyList(),
    val floorSelectedOption: Floor? = null,
    val floorError: Boolean = false,
    val digiCode: String? = null,
    val comment: String? = null,
    val commentMaxLength: Int = 256,
    val suggestions: List<Pair<AddressAutoComplete?, Any>>? = null,
    val isLoadingSuggestions: Boolean = false,
    val isMainAddress: Boolean = false,
    val checksum: String? = null,
    val needRectification: Boolean = false,
    val isLoading: Boolean = false,
    val showAddressNotFoundPopup: Boolean = false,
    val errorAutocompleteAddress: AddressAutoComplete? = null
) {
    val showSearchView get() = suggestions != null
}
