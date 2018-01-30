package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.utils.Now
import io.reactivex.Completable

class VerifyLoyaltyCardUseCase(private val repository: LoyaltyRepository,
                               private val now: Now) {
    fun execute(quadruplet: Quadruplet): Completable {
        return repository.verifyLoyaltyCard(quadruplet, now.zonedDateTime())
    }
}

open class LoyaltyException : Exception()

class BadMatchingException(val loyaltyMessage: String) : LoyaltyException()
class CanceledException : LoyaltyException()
class BadCardNumberException : LoyaltyException()