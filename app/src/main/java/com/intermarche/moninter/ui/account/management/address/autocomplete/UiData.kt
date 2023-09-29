package com.intermarche.moninter.ui.account.management.address.autocomplete

import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.ui.account.management.address.autocomplete.AutoCompleteAddressViewModel.Companion.buildSuggestionsList
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import proguard.annotation.Keep

data class AutoCompleteUiState(
    val address: String = "",
    val addressInput: String = "",
    val selectedAddress: AddressAutoComplete? = null,
    val country: String = "",
    val supplements: List<String> = emptyList(),
    val supplement: String? = null,
    val suggestions: List<Pair<AddressAutoComplete, LabelHolder>> =
        buildSuggestionsList(emptyList()),
    val isLoadingSuggestions: Boolean = false,
    val isMainAddress: Boolean = false,
    val checksum: String? = null,
    val needRectification: Boolean = false,
    val isLoading: Boolean = false,
    val addressNotFoundError: DialogUIState? = null,
)

@Keep
sealed class UserInteractions {
    @Keep
    data class OnAddressInputChange(val address: String) : UserInteractions()

    @Keep
    data class OnSelectSuggestion(val suggestion: AddressAutoComplete) : UserInteractions()

    @Keep
    object OnBackPressed : UserInteractions()

    @Keep
    object OnDismissRetrieveLocation : UserInteractions()
}

@Keep
sealed class Events {
    @Keep
    data class Finish(val result: Int? = null) : Events()

    @Keep
    data class ShowError(val throwable: Throwable) : Events()

    @Keep
    data class RetrieveLocation(val address: String, val zipCode: String, val city: String?) :
        Events()
}
