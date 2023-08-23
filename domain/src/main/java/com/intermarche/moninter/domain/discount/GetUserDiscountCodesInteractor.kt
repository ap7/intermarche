package com.intermarche.moninter.domain.discount

import com.intermarche.moninter.domain.UserProfile
import io.reactivex.Single

class GetUserDiscountCodesInteractor(
    private val userProfile: UserProfile,
    private val discountCodeRepository: DiscountCodeRepository,
) {

    fun execute(): Single<List<BenefitCode>> {
        val accountId = userProfile.getAuthProfile()?.accountId
            ?: return Single.error(IllegalStateException("An account should exist at that point"))
        // All filtering has been processed by backend service
        return discountCodeRepository.getCodes(accountId)
    }
}
