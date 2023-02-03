package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.AuthStateRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import io.reactivex.Observable
import io.reactivex.Single

class SignOutUseCase(
    private val authStateManager: AuthStateRepository,
    private val onlinePreferences: OnlinePreferences,
    private val localPreferences: LocalPreferences,
    private val userSession: UserSession,
    private val syncAccountInteractor: SyncAccountInteractor,
    private val loyaltyRepository: LoyaltyRepository
) {

    fun doSignOut(): Single<SignOutInfos> {
        return Single.fromCallable {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
            val loyaltyId = onlinePreferences.getAccount()?.toLoyaltyIdentifiers()
            userSession.signOut()
            syncAccountInteractor.reinitCache()
            localPreferences.removeLsUpdateRequest()
            Pair(rcId, loyaltyId)
        }.flatMap { (rcId, loyaltyId) ->
            if (loyaltyId != null)
                loyaltyRepository.getLoyaltyInfos(
                    loyaltyIdentifiers = loyaltyId,
                    forceLoad = false,
                    withCacheFallBack = true
                ).map { SignOutInfos(rcId, it.infos?.stickersBalances) }
            else Single.just(SignOutInfos(rcId, null))
        }
    }

    fun shouldSignOut(): Observable<Unit> {
        return authStateManager.observesAuthorized()
            .distinctUntilChanged()
            .filter { !it && onlinePreferences.containsAccount() }.map { Unit }
    }

    fun getEndSessionUrl(): String? = authStateManager.getEndSessionUrl()
}

data class SignOutInfos(
    val rcId: String? = null,
    val stickersBalances: List<StickersBalance>? = null
)
