package com.intermarche.moninter.domain.loyalty

 import com.intermarche.moninter.domain.utils.Now
import io.reactivex.Completable
 import io.reactivex.Single

class VerifyLoyaltyCardUseCase(private val repository: LoyaltyRepository,
                               private val now: Now) {
    /**
     * @return whether the verified card is operational.
     */
    fun execute(quadruplet: Quadruplet): Single<Boolean> {
        return repository.verifyLoyaltyCard(quadruplet, now.zonedDateTime())
    }
}

data class LoyaltyException(val type: Type) : Exception() {
    enum class Type { CANCELED, BAD_MATCHING, UNKNOWN_CARD, CARD_OUTDATED }
}
