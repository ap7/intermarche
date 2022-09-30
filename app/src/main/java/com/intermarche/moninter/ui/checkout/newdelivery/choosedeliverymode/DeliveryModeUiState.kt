package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class DeliveryModeUiState(
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    val freeLabel: LabelHolder?,
    val storeName: String,
    val timeslotsCountLabel: LabelHolder,
    val timeslotsStartLabel: LabelHolder,
    val timeslotsEndLabel: LabelHolder,
    val expanded: Boolean
)
