package com.intermarche.moninter.domain.loyalty

 import com.intermarche.moninter.domain.utils.Now
import io.reactivex.Completable

class VerifyLoyaltyCardUseCase(private val repository: LoyaltyRepository,
                               private val now: Now) {
    fun execute(quadruplet: Quadruplet): Completable {
        return repository.verifyLoyaltyCard(quadruplet, now.zonedDateTime())
    }
}

data class LoyaltyException(val type: Type,val cardNumber: String?=null) : Exception() {
    enum class Type { CANCELED, BAD_MATCHING, UNKNOWN_CARD }
}
