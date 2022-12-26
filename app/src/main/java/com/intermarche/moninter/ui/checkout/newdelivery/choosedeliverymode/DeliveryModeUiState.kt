package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class DeliveryModeUiState(
    val accessMode: Store.AccessMode,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    val freeLabel: LabelHolder?,
    val deliveryAddress: String,
    val timeslotsCountLabel: LabelHolder,
    val timeslotsStartLabel: LabelHolder,
    val timeslotsEndLabel: LabelHolder,
    val infos: DeliveryModeInfosUiState
)

sealed class DeliveryModeInfosUiState(
    open val minAmount: LabelHolder
)

data class DriveCardInfosUiState(
    override val minAmount: LabelHolder,
    val paymentModes: List<LabelHolder>,
    val deliveryAmount: PricingDetailRowUiState
) : DeliveryModeInfosUiState(minAmount = minAmount)

data class ShippingCardInfosUiState(
    override val minAmount: LabelHolder,
    val maxVolume: String?,
    val shippingAmounts: List<PricingDetailRowUiState>
) : DeliveryModeInfosUiState(minAmount = minAmount)
