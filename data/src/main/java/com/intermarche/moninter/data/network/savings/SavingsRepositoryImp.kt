package com.intermarche.moninter.data.network.savings

import com.intermarche.moninter.domain.savings.LoyaltySavings
import com.intermarche.moninter.domain.savings.SavingsRepository
import io.reactivex.Single

class SavingsRepositoryImp(private val savingsApi: SavingsApi) :
    SavingsRepository {

    override fun getSavingsByMonths(
        accountId: String,
        previousMonths: Int,
    ): Single<LoyaltySavings> {
        return savingsApi.getSavings(accountId, previousMonths, year = null)
            .map {
                LoyaltySavings(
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

    override fun getSavingsByYears(accountId: String, year: Int): Single<LoyaltySavings> {
        return savingsApi.getSavings(accountId, previousMonths = null, year = year)
            .map {
                LoyaltySavings(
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
