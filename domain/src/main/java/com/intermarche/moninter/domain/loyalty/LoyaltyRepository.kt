package com.intermarche.moninter.domain.loyalty

import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

interface LoyaltyRepository {
    fun getLoyaltyInfos(loyaltyNumber: String, firstName: String, lastName: String, birthDate: LocalDate?, dateTime: ZonedDateTime = ZonedDateTime.now(), forceLoad: Boolean = false, verifyCardStatus: Boolean = false): Single<LoyaltyState>
    fun deleteLoyaltyCard(accountId: String, firstName: String?, lastName: String?, oldCartNumber: String?): Completable
    fun activateLoyaltyCard(accountNumber: String, attachCard: Boolean, activeCard: Boolean, optins: LoyaltyActivationOptin?, birthDate: LocalDate?, firstName: String?, lastName: String?, pdvId: String?, fidNumber: String?, email: String?): Completable
}
