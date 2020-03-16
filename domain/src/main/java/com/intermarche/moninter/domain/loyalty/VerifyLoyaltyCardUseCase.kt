package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.utils.Now
import io.reactivex.Single

class VerifyLoyaltyCardUseCase(private val repository: LoyaltyRepository,
                               private val now: Now) {

    fun execute(quadruplet: Quadruplet,verifyCardStatus: Boolean): Single<LoyaltyState> {
        return repository.getLoyaltyInfos(loyaltyNumber = quadruplet.cardNumber, firstName = quadruplet.firstName, lastName = quadruplet.lastName, birthDate = quadruplet.birthDate, dateTime = now.zonedDateTime(), forceLoad = true,verifyCardStatus = verifyCardStatus)
    }
}

data class LoyaltyException(val type: Type) : Exception() {
    enum class Type { CANCELED, BAD_MATCHING, UNKNOWN_CARD, CARD_OUTDATED }
}
