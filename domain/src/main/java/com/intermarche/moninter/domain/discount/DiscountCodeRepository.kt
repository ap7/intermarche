package com.intermarche.moninter.domain.discount

import io.reactivex.Single

interface DiscountCodeRepository {
    fun validateDiscountCode(
        accountId: String,
        discountCode: String,
        deliveryType: String?
    ): Single<BenefitCode>

    fun getCodes(accountId: String): Single<List<BenefitCode>>
}
