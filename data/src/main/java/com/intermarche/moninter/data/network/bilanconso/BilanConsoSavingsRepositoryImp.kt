package com.intermarche.moninter.data.network.bilanconso

import com.intermarche.moninter.domain.bilanconso.BilanConsoSavings
import com.intermarche.moninter.domain.bilanconso.BilanConsoSavingsRepository
import io.reactivex.Single

class BilanConsoSavingsRepositoryImp(private val bilanConsoApi: BilanConsoApi) : BilanConsoSavingsRepository {

    override fun getSavings(accountId: String, previousMonths: Int): Single<BilanConsoSavings> {
        return bilanConsoApi.getSavings(accountId, previousMonths)
                .map {
                   BilanConsoSavings(it.totalSavedAmount, it.loyaltyCardEarnedAmount, it.immediateDiscountAmount,
                   it.loyaltyCardTotalAmount, it.loyaltyCardUnlimitedAmount, it.loyaltyCardLimitedAmount,
                   it.loyaltyCardLimitedAmountEndDate, it.loyaltyCardAmountCalculDate)
                }
    }
}
