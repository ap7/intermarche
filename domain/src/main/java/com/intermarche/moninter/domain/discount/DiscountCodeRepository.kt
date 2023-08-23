package com.intermarche.moninter.domain.discount

import com.intermarche.moninter.domain.store.delivery.DeliveryType
import io.reactivex.Single

interface DiscountCodeRepository {
    fun validateDiscountCode(
        accountId: String,
        discountCode: String,
        deliveryType: DeliveryType?,
    ): Single<BenefitCode>

    fun getCodes(accountId: String): Single<List<BenefitCode>>
}
