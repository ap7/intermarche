package com.intermarche.moninter.ui.account.management.discount

import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.isPtFlavor
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.games.UrlRedirectionData
import com.intermarche.moninter.ui.account.management.AdvantageTileTypeUI
import com.intermarche.moninter.ui.loading

@Keep
data class AccountAdvantageUiState(
    val loyaltyStatus: LoyaltyStatus = LoyaltyStatus.None,
    val loyaltyData: State<LoyaltyInfosUIData> = loading(),
    val listAdvantagesTiles: List<AdvantageTileTypeUI> = emptyList(),
    val tilesLoading: Boolean = true,
    val visitsInfosData: VisitDiscountUIData? = if (isPtFlavor()) null else VisitDiscountUIData(),
    val voucherInfosData: VoucherInfosUIData = VoucherInfosUIData(),
    val evoucherUrl: String? = null,
    val winningChallengesUrl: String? = null,
    val redirection: AccountAdvantagesRedirection? = null,
    val dateInstall: String? = null,
)

@Keep
enum class AccountAdvantagesRedirection {
    EVOUCHER, WINNING_CHALLENGES
}

@Keep
sealed class AdvantagesEvent {
    object RedirectToIncentive : AdvantagesEvent()
    object UpdateOptionsMenu : AdvantagesEvent()
    object ForceSignOut : AdvantagesEvent()
    data class RedirectionData(val redirection: UrlRedirectionData) : AdvantagesEvent()
}
