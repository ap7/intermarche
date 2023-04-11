package com.intermarche.moninter.domain.loyalty

import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

interface LoyaltyRepository {
    fun getLoyaltyInfos(
        loyaltyIdentifiers: LoyaltyIdentifiers,
        dateTime: ZonedDateTime = ZonedDateTime.now(),
        forceLoad: Boolean = false,
        verifyCardStatus: Boolean = false,
        withCacheFallBack: Boolean = true
    ): Single<LoyaltyState>

    suspend fun deleteLoyaltyCard(
        accountId: String,
        firstName: String?,
        lastName: String?,
        oldCartNumber: String?
    ): Result<Unit>

    fun activateLoyaltyCard(
        accountNumber: String,
        attachCard: Boolean,
        activeCard: Boolean,
        optins: LoyaltyActivationOptin?,
        birthDate: LocalDate?,
        firstName: String?,
        lastName: String?,
        pdvId: String?,
        fidNumber: String?,
        email: String?,
        gender: Int?,
        address1: String?,
        address2: String?,
        address3: String?,
        address4: String?,
        tel: String?,
        mob: String?,
        tosData: List<LoyaltyTosData>?
    ): Completable

    suspend fun getWalletActivationUrl(
        customerId: String
    ): Result<LoyaltyWallet>

    suspend fun getLoyaltyToken(
        customerId: String
    ): Result<String>

    suspend fun issueLoyaltyCard(
        accountId: String,
        cardNumber: String?,
        tosData: List<LoyaltyTosData>
    ): Result<Unit>
}
