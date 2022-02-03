package com.intermarche.moninter.ui.home

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot

data class HomeUiState(
    val store: Store? = null,
    val driveTimeSlot: NextTimeSlot? = null,
    val ladTimeSlot: NextTimeSlot? = null,
    val storeMessage: String? = null,
    val isRedoOrder: Boolean? = null,
    val isRedoOrderNewFeatureVisible: Boolean = false,
    val orderInfo: UiLastOrder? = null
)
