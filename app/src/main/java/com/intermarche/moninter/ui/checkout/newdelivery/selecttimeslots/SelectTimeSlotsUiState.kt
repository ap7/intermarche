package com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots

import androidx.annotation.StringRes
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class TimeSlotsUiState(
    @StringRes val screenTitle: Int,
    @StringRes val title: Int,
    val accessMode: Store.AccessMode,
    val days: List<DayUiState>,
    val shippingAddress: String?,
    val shouldShowLegalNoticeDialog: Boolean = false,
)

data class DayUiState(
    val label: String,
    val remainingSlots: LabelHolder? = null,
    val full: Boolean = false,
    val timeSlots: List<TimeSlotUiState>,
)

data class TimeSlotUiState(
    val id: Int,
    val label: LabelHolder,
    val cost: LabelHolder? = null,
    val available: Boolean = true,
    val offered: Boolean = false,
)
