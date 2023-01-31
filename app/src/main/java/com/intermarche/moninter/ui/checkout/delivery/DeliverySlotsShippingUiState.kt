package com.intermarche.moninter.ui.checkout.delivery

import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel

data class DeliverySlotsShippingUiState(
    val type: Type = Type.LOADING,
    val isLoading: Boolean = true,
    val emptyStateModel: EmptyStateModel? = null,
    val address: String = "",
) {
    enum class Type {
        LOADING, OK, EMPTY_STATE, SHOULD_VERIFY, VERIFY
    }
}
