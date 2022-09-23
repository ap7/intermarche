package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Keep
data class LoyaltyState(
    val infos: Infos?,
    val status: Status
) {

    @Keep
    data class Infos(
        val loyaltyNumber: String,
        val visitsInProgress: Int,
        val minVisitsForBonus: Int,
        val balance: Long,
        val storeId: String,
        val dateTime: ZonedDateTime,
        val bonusSentence: String? = null,
        val balanceReset: BalanceReset? = null,
        val operational: Boolean,
        val stickersBalances: List<StickersBalance>
    )

    /**
     * Information about balance reset. A balance reset is when the fidelized user loses what he had gained.
     * Referenced information contains the lost amount, and dates when this happens.
     */
    @Keep
    data class BalanceReset(
        val amount: Int,
        val lastUpdateDate: LocalDate,
        val endDate: LocalDate
    )

    @Keep
    data class StickersBalance(
        val code: String,
        val balance: Int,
        val dateTime: ZonedDateTime?
    )

    @Keep
    enum class Status {
        OK, CANCELED, NO_LOYALTY, NOT_CONNECTED, INELIGIBLE, CHECK
    }
}

val LoyaltyState.Infos.currentAdvantagePercent: Int
    get() = if (visitsInProgress >= minVisitsForBonus - 1) 10 else 5
