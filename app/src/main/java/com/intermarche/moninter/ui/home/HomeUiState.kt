package com.intermarche.moninter.ui.home

import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder

data class HomeUiState(
    val store: Store? = null,
    val driveTimeSlot: NextTimeSlot? = null,
    val ladTimeSlot: NextTimeSlot? = null,
    val orderInfo: UiLastOrder? = null,
    val headerState: HomeHeaderState = HomeHeaderState(),
    val loyaltyUiData: HomeLoyaltyUiData = UndefinedHomeLoyaltyUiData,
    val portugalLoyaltyUiData: HomePortugalLoyaltyUiData = UndefinedLoyaltyPortugalUiData,
    val consumerPromotionProductUiData: ConsumerPromotionProductUiData? = null,
) {
    val showTimeSlots: Boolean
        get() = if (isPtFlavor()) {
            driveTimeSlot != null || ladTimeSlot != null
        } else {
            ladTimeSlot != null
        }
}

data class HomeHeaderState(
    val userName: String = "",
    @StringRes val messagePrefixRes: Int = R.string.welcome_home_screen,
)

// Special Portugal
sealed class HomePortugalLoyaltyUiData
data class LoyaltyBalanceUiState(val description: String = "", val balance: String = "")
data class LoyaltyPortugalUiState(
    val mainBalanceUiState: LoyaltyBalanceUiState,
    val loyaltyBalancesUiState: List<LoyaltyBalanceUiState> = emptyList(),
) : HomePortugalLoyaltyUiData()

object EmptyLoyaltyPortugalUiData : HomePortugalLoyaltyUiData()
object UndefinedLoyaltyPortugalUiData : HomePortugalLoyaltyUiData()

data class ConsumerPromotionProductUiData(
    val title: LabelHolder,
    val description: LabelHolder? = null,
    val blocType: PromotionType,
)

sealed class HomeLoyaltyUiData
data class LoyaltyCardUiData(val balance: String, val lastUpdateDate: String) : HomeLoyaltyUiData()
object EmptyLoyaltyUiData : HomeLoyaltyUiData()
object UndefinedHomeLoyaltyUiData : HomeLoyaltyUiData()
object UserProLoyaltyUiData : HomeLoyaltyUiData()

enum class PromotionType {
    PROMOTION_PRODUCT,
    NEUTRAL_PROMOTION_PRODUCT,
    WITHOUT_PROMOTION,
}
