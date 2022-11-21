package com.intermarche.moninter.ui.home

import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountUIData

data class HomeUiState(
    val store: Store? = null,
    val driveTimeSlot: NextTimeSlot? = null,
    val ladTimeSlot: NextTimeSlot? = null,
    val storeMessage: String? = null,
    val isRedoOrder: Boolean? = null,
    val isRedoOrderNewFeatureVisible: Boolean = false,
    val orderInfo: UiLastOrder? = null,
    val loyaltyState: Pair<LoyaltyState?, VisitDiscountUIData?>? = null
)
