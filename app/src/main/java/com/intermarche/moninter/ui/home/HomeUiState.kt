package com.intermarche.moninter.ui.home

import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountUIData

data class HomeUiState(
    val showReceipt: Boolean = false,
    val store: Store? = null,
    val driveTimeSlot: NextTimeSlot? = null,
    val ladTimeSlot: NextTimeSlot? = null,
    val orderInfo: UiLastOrder? = null,
    val loyaltyState: Triple<LoyaltyState?, VisitDiscountUIData?, LoyaltyPortugalUiState?>? = null,
    val headerState: HomeHeaderState = HomeHeaderState(),
    val consumerPromotionBlocLoyaltyState: ConsumerPromotionBlocLoyaltyState = ConsumerPromotionBlocLoyaltyState(),
    val consumerPromotionProductUiDataState: ConsumerPromotionProductUiDataState? = null
)

data class HomeHeaderState(
    val userName: String? = null,
    @StringRes val messagePrefixRes: Int = R.string.welcome_home_screen
)

// Special Portugal
data class LoyaltyBalanceUiState(val description: String, val balance: String)

data class LoyaltyPortugalUiState(
    val mainBalanceUiState: LoyaltyBalanceUiState,
    val loyaltyBalancesUiState: List<LoyaltyBalanceUiState>
)

data class ConsumerPromotionProductUiDataState(
    val highLightText: String,
    val secondaryText: String,
    val blocType: PromotionType = PromotionType.WITHOUT_PROMOTION
)

data class ConsumerPromotionBlocLoyaltyState(
    val blocLoyaltyHighLightText: String = "",
    val blocLoyaltySecondaryText: String = "",
    val loyaltyType: LoyaltyType = LoyaltyType.WITHOUT_LOYALTY_CARD
)

enum class LoyaltyType {
    WITH_LOYALTY_CARD,
    WITHOUT_LOYALTY_CARD
}

enum class PromotionType {
    PROMOTION_PRODUCT,
    NEUTRAL_PROMOTION_PRODUCT,
    WITHOUT_PROMOTION
}
