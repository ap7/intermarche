package com.intermarche.moninter.domain.loyalty

import com.intermarche.moninter.domain.account.Account
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime

interface LoyaltyRepository {
    fun getLoyaltyInfos(
        loyaltyIdentifiers: LoyaltyIdentifiers,
        dateTime: ZonedDateTime = ZonedDateTime.now(),
        forceLoad: Boolean = false,
        withCacheFallBack: Boolean = true,
    ): Single<LoyaltyState>

    suspend fun deleteLoyaltyCard(
        accountId: String,
        firstName: String?,
        lastName: String?,
        oldCartNumber: String?,
    ): Result<Unit>

    suspend fun getWalletActivationUrl(
        customerId: String,
    ): Result<LoyaltyWallet>

    suspend fun getLoyaltyData(
        account: Account,
    ): Result<LoyaltyDataEncrypted>

    suspend fun issueLoyaltyCard(
        accountId: String,
        cardNumber: String?,
        tosData: List<LoyaltyTosData>,
    ): Result<Unit>
}
