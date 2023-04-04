package com.intermarche.moninter.ui.home

import androidx.annotation.StringRes
import com.intermarche.moninter.R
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
    val loyaltyState: Triple<LoyaltyState?, VisitDiscountUIData?, LoyaltyPortugalUiState?>? = null,
    val headerState: HomeHeaderState = HomeHeaderState()
)

data class HomeHeaderState(
    val backgroundUrl: String? = null,
    val titleText: String? = null,
    @StringRes val titlePrefixRes: Int = R.string.bonjour_home_screen
)

// Special Portugal
data class LoyaltyBalanceUiState(val description: String, val balance: String)

data class LoyaltyPortugalUiState(
    val mainBalanceUiState: LoyaltyBalanceUiState,
    val loyaltyBalancesUiState: List<LoyaltyBalanceUiState>
)
