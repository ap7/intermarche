package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences

class CreateLoyaltyCardUseCase(
    private val loyaltyRepository: LoyaltyRepository,
    private val onlinePreferences: OnlinePreferences,
) {
    suspend fun createLoyaltyCard(loyaltyTosData: List<LoyaltyTosData>) =
        onlinePreferences.getAuthProfile()?.accountId?.let { accountId ->
            loyaltyRepository.issueLoyaltyCard(
                accountId = accountId,
                cardNumber = null,
                tosData = loyaltyTosData,
            )
        } ?: Result.failure(NoAccountFound())

    suspend fun attachLoyaltyCard(
        cardNumber: String,
        loyaltyTosData: List<LoyaltyTosData>,
    ) = onlinePreferences.getAuthProfile()?.accountId?.let { accountId ->
        loyaltyRepository.issueLoyaltyCard(
            accountId = accountId,
            cardNumber = cardNumber,
            tosData = loyaltyTosData,
        )
    } ?: Result.failure(NoAccountFound())
}
