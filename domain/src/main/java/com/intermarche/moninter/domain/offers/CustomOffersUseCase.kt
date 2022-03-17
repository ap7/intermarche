package com.intermarche.moninter.domain.offers

import com.intermarche.moninter.domain.UserProfile

class CustomOffersUseCase(
    private val repo: CustomOffersRepository,
    private val userProfile: UserProfile
) {

    suspend fun getCustomOffers(userId: String, cardId: String): Result<CustomOfferResponse> {
        return repo.getCustomOffers(userId, cardId)
    }

    suspend fun getAccountID(): String? {
        return userProfile.getAuthProfile()?.accountId
    }
}
