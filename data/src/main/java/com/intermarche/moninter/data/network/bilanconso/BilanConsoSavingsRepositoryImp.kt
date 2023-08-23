package com.intermarche.moninter.data.network.bilanconso

import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavingsRepository
import io.reactivex.Single

class BilanConsoSavingsRepositoryImp(private val bilanConsoApi: BilanConsoApi) :
    BilanConsoSavingsRepository {

    override fun getSavingsByMonths(
        accountId: String,
        previousMonths: Int,
    ): Single<BilanConsoSavings> {
        return bilanConsoApi.getSavings(accountId, previousMonths, year = null)
            .map {
                BilanConsoSavings(
                    it.totalSavedAmount,
                    it.loyaltyCardEarnedAmount,
                    it.immediateDiscountAmount,
                    it.loyaltyCardTotalAmount,
                    it.loyaltyCardLimitedAmount,
                    it.loyaltyCardLimitedAmountEndDate,
                    it.loyaltyCardAmountCalculDate,
                )
            }
    }

    override fun getSavingsByYears(accountId: String, year: Int): Single<BilanConsoSavings> {
        return bilanConsoApi.getSavings(accountId, previousMonths = null, year = year)
            .map {
                BilanConsoSavings(
                    it.totalSavedAmount,
                    it.loyaltyCardEarnedAmount,
                    it.immediateDiscountAmount,
                    it.loyaltyCardTotalAmount,
                    it.loyaltyCardLimitedAmount,
                    it.loyaltyCardLimitedAmountEndDate,
                    it.loyaltyCardAmountCalculDate,
                )
            }
    }
}
