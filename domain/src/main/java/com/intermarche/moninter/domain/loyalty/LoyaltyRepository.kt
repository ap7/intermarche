package com.intermarche.moninter.domain.loyalty

import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

interface LoyaltyRepository {
    fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, dateTime: ZonedDateTime = ZonedDateTime.now()): Single<LoyaltyState>
    fun deleteLoyaltyCard(accountId: String): Completable
}

data class LoyaltyException(val type: Type) : Exception() {
    enum class Type {
        CANCELED, BAD_MATCHING, UNKNOWN
    }
}

data class LoyaltyState(val infos: Infos?,
                        val status: Status) {

    data class Infos(val loyaltyNumber: String,
                     val visitsInProgress: Int,
                     val minVisitsForBonus: Int,
                     val currentBonusRate: Int,
                     val currentBonus: Int,
                     val balance: Long,
                     val storeId: String,
                     val dateTime: ZonedDateTime,
                     val balanceReset: BalanceReset? = null)

    /**
     * Information about balance reset. A balance reset is when the fidelized user loses what he had gained.
     * Referenced information contains the lost amount, and dates when this happens.
     */
    data class BalanceReset(
            val amount:Int,
            val lastUpdateDate: LocalDate,
            val endDate: LocalDate
    )

    enum class Status {
        OK, CANCELED
    }
}

