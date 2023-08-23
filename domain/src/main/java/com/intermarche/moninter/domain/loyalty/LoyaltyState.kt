package com.intermarche.moninter.domain.loyalty

import androidx.annotation.Keep
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Keep
data class LoyaltyState(
    val infos: Infos?,
    val status: Status,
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
        val stickersBalances: List<StickersBalance>,
        val balanceList: List<LoyaltyBalance> = emptyList(),
    )

    @Keep
    sealed class LoyaltyBalance(open val value: Long, open val loyaltyChannel: LoyaltyChannel) {
        @Keep
        data class Pending(
            @Transient override val value: Long,
            val startDate: ZonedDateTime,
            @Transient override val loyaltyChannel: LoyaltyChannel,
        ) :
            LoyaltyBalance(value, loyaltyChannel)

        @Keep
        data class Deferred(
            @Transient override val value: Long,
            val startDate: ZonedDateTime,
            val endDate: ZonedDateTime,
            @Transient override val loyaltyChannel: LoyaltyChannel,
        ) :
            LoyaltyBalance(value, loyaltyChannel)

        @Keep
        data class Available(
            @Transient override val value: Long,
            @Transient override val loyaltyChannel: LoyaltyChannel,
        ) :
            LoyaltyBalance(value, loyaltyChannel)
    }

    @Keep
    enum class LoyaltyChannel(val order: Int) {
        COMMON(0), PDV(1), POSTO(2)
    }

    /**
     * Information about balance reset. A balance reset is when the fidelized user loses what he had gained.
     * Referenced information contains the lost amount, and dates when this happens.
     */
    @Keep
    data class BalanceReset(
        val amount: Int,
        val lastUpdateDate: LocalDate,
        val endDate: LocalDate,
    )

    @Keep
    data class StickersBalance(
        val code: String,
        val balance: Int,
        val dateTime: ZonedDateTime?,
    )

    @Keep
    enum class Status {
        OK, CANCELED, NO_LOYALTY, NOT_CONNECTED, INELIGIBLE, CHECK
    }
}

val LoyaltyState.Infos.currentAdvantagePercent: Int
    get() = if (visitsInProgress >= minVisitsForBonus - 1) 10 else 5
