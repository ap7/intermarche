package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       private val itmConnectProvider: ItmConnectProvider,
                       private val syncAccountInteractor: SyncAccountInteractor) {

    fun signOut(): Completable {
        return Completable.fromCallable { userSession.signOut() }
    }

    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()

    fun getEndSessionUrl() = itmConnectProvider.authStateManager.getEndSessionUrl()

    fun requestSync(): Completable = syncAccountInteractor.doSync()

    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()
}
