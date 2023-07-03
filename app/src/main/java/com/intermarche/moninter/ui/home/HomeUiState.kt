package com.intermarche.moninter.ui.home

import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot

data class HomeUiState(
    val store: Store? = null,
    val driveTimeSlot: NextTimeSlot? = null,
    val ladTimeSlot: NextTimeSlot? = null,
    val orderInfo: UiLastOrder? = null,
    val headerState: HomeHeaderState = HomeHeaderState(),
    val loyaltyUiData: HomeLoyaltyUiData = UndefinedHomeLoyaltyUiData,
    val portugalLoyaltyUiData: HomePortugalLoyaltyUiData = UndefinedLoyaltyPortugalUiData,
    val consumerPromotionProductUiDataState: ConsumerPromotionProductUiDataState? = null
)

data class HomeHeaderState(
    val userName: String = "",
    @StringRes val messagePrefixRes: Int = R.string.welcome_home_screen
)

// Special Portugal
sealed class HomePortugalLoyaltyUiData
data class LoyaltyBalanceUiState(val description: String = "", val balance: String = "")
data class LoyaltyPortugalUiState(
    val mainBalanceUiState: LoyaltyBalanceUiState,
    val loyaltyBalancesUiState: List<LoyaltyBalanceUiState> = emptyList()
) : HomePortugalLoyaltyUiData()

object EmptyLoyaltyPortugalUiData : HomePortugalLoyaltyUiData()
object UndefinedLoyaltyPortugalUiData : HomePortugalLoyaltyUiData()

data class ConsumerPromotionProductUiDataState(
    val highLightText: String,
    val secondaryText: String,
    val blocType: PromotionType = PromotionType.WITHOUT_PROMOTION
)

sealed class HomeLoyaltyUiData
data class LoyaltyCardUiData(val balance: String, val lastUpdateDate: String) : HomeLoyaltyUiData()
object EmptyLoyaltyUiData : HomeLoyaltyUiData()
object UndefinedHomeLoyaltyUiData : HomeLoyaltyUiData()

enum class PromotionType {
    PROMOTION_PRODUCT,
    NEUTRAL_PROMOTION_PRODUCT,
    WITHOUT_PROMOTION
}
