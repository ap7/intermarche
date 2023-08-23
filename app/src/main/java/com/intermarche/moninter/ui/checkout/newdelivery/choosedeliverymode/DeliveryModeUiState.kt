package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.cart.MessageWithMoreInfoUiState
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class ChooseDeliveryModeUiState(
    val isLoading: Boolean,
    val emptyState: EmptyStateModel? = null,
)

data class DeliveryModeUiState(
    val accessMode: Store.AccessMode,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    val freeLabel: MessageWithMoreInfoUiState?,
    val deliveryAddress: String?,
    val timeslotsCountLabel: LabelHolder,
    val timeslotsStartLabel: LabelHolder,
    val timeslotsEndLabel: LabelHolder,
    val infos: DeliveryModeInfosUiState,
    val error: DeliveryModeErrorUiState?,
)

data class DeliveryModeInfosUiState(
    @StringRes val timetableLabelRes: Int?,
    val storeTimetable: List<Pair<String, String>>?,
    val conditions: List<LabelHolder>,
    val paymentModes: List<LabelHolder>,
    @StringRes val deliveryCostSubtitle: Int?,
    val hasDeliveryPricingHelp: Boolean,
    val deliveryCost: List<PricingDetailRowUiState>,
    val deliveryCostsConditions: Boolean,
    val deliveryOfferedPdvOnly: Boolean,
) {
    companion object {
        val empty = DeliveryModeInfosUiState(
            timetableLabelRes = null,
            storeTimetable = null,
            conditions = emptyList(),
            paymentModes = emptyList(),
            deliveryCostSubtitle = null,
            deliveryCost = emptyList(),
            hasDeliveryPricingHelp = false,
            deliveryCostsConditions = false,
            deliveryOfferedPdvOnly = false,
        )
    }
}

data class DeliveryModeErrorUiState(
    val title: LabelHolder?,
    val message: LabelHolder,
    @StringRes val cta: Int = R.string.empty,
    val isBlocking: Boolean = true,
    val isAddressError: Boolean = false,
    val isAddressRectificationError: Boolean = false,
)
