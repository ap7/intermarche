package com.intermarche.moninter.ui.loyalty

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.home.LoyaltyPortugalUiState
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.formatPriceFromDecimals

fun LoyaltyState.LoyaltyChannel.getLoyaltyChanelString(): String {
    return when (this) {
        LoyaltyState.LoyaltyChannel.COMMON -> ""
        LoyaltyState.LoyaltyChannel.PDV -> getStringI18N(R.string.pdv_loyalty_channel)
        LoyaltyState.LoyaltyChannel.POSTO -> getStringI18N(R.string.poc_loyalty_channel)
    }
}

fun LoyaltyState.LoyaltyBalance.mapToUiState(): LoyaltyBalanceUiState {
    return when (this) {
        is LoyaltyState.LoyaltyBalance.Available -> {
            LoyaltyBalanceUiState(
                description = getStringI18N(
                    R.string.available_balance_channel,
                    this.loyaltyChannel.getLoyaltyChanelString(),
                ),
                balance = this.value.formatPriceFromDecimals(),
            )
        }
        is LoyaltyState.LoyaltyBalance.Deferred -> {
            LoyaltyBalanceUiState(
                balance = this.value.formatPriceFromDecimals(),
                description = getStringI18N(
                    R.string.deffred_loyalty_balance,
                    this.loyaltyChannel.getLoyaltyChanelString(),
                    DateFormatter.format(this.startDate),
                    DateFormatter.format(this.endDate),
                ),
            )
        }
        is LoyaltyState.LoyaltyBalance.Pending -> LoyaltyBalanceUiState(
            balance = this.value.formatPriceFromDecimals(),
            description = getStringI18N(
                R.string.pending_loyalty_balance,
                this.loyaltyChannel.getLoyaltyChanelString(),
                DateFormatter.format(this.startDate),
            ),
        )
    }
}

fun LoyaltyState.Infos.mapToPortugalUiState(): LoyaltyPortugalUiState {
    val mainBalanceUiState = LoyaltyBalanceUiState(
        getStringI18N(R.string.available_balance_loyalty),
        this.balance.formatPriceFromDecimals(),
    )
    val loyaltyBalancesUiState = this.balanceList.map {
        it.mapToUiState()
    }
    return LoyaltyPortugalUiState(mainBalanceUiState, loyaltyBalancesUiState)
}
