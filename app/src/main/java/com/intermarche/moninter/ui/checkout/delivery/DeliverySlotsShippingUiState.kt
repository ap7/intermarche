package com.intermarche.moninter.ui.checkout.delivery

import com.intermarche.moninter.domain.account.AddressAutoComplete
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class DeliverySlotsShippingUiState(
    val type: Type = Type.LOADING,
    val isLoading: Boolean = true,
    val emptyStateModel: EmptyStateModel? = null,
    val invalidAddress: UserAddress? = null,
    val isValid: Boolean = false,
    val address: String = "",
    val suggestions: List<Pair<AddressAutoComplete, LabelHolder>>? = null,
    val isSuggestionsExpanded: Boolean = false,
    val showAddressNotFoundPopup: Boolean = false,
    val selectedAddress: AddressAutoComplete? = null,
    val addressError: Boolean = false,

    val supplements: List<String> = emptyList(),
    val supplement: String? = null,
) {
    enum class Type {
        LOADING, OK, EMPTY_STATE, SHOULD_VERIFY, VERIFY
    }
}
