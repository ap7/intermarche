package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.utils.Now
import io.reactivex.Single

class VerifyLoyaltyCardUseCase(
    private val repository: LoyaltyRepository,
    private val now: Now
) {

    fun execute(loyaltyIdentifiers: LoyaltyIdentifiers): Single<LoyaltyState> {
        return repository.getLoyaltyInfos(
            loyaltyIdentifiers,
            dateTime = now.zonedDateTime(),
            forceLoad = true,
            verifyCardStatus = true
        )
    }
}

data class LoyaltyException(val type: Type) : Exception() {
    enum class Type { CANCELED, BAD_MATCHING, UNKNOWN_CARD, CARD_OUTDATED }
}
