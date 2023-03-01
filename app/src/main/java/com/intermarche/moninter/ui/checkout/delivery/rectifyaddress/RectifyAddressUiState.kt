package com.intermarche.moninter.ui.checkout.delivery.rectifyaddress

import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class RectifyAddressUiState(
    val isLoading: Boolean = true,
    val invalidAddress: UserAddress? = null,
    val isValid: Boolean = false,
    val address: String = "",
    val suggestions: List<Pair<AddressAutoComplete, LabelHolder>>? = null,
    val isSuggestionsExpanded: Boolean = false,
    val selectedAddress: AddressAutoComplete? = null,
    val addressError: Boolean = false,
    val supplements: List<String> = emptyList(),
    val supplement: String? = null,
)
