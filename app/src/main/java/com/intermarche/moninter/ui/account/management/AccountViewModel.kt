package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class AccountViewModel(private val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       private val itmConnectProvider: ItmConnectProvider,
                       private val syncAccountInteractor: SyncAccountInteractor) {

    val isConnected: Boolean
        get() = userSession.isSignedIn()

    private val compositeDisposable = CompositeDisposable()

    fun onResume() {
        compositeDisposable += syncAccountInteractor.doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }

    fun signOut(): Completable {
        return Completable.fromCallable { userSession.signOut() }
    }

    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()

    val endSessionUrl
        get() = itmConnectProvider.authStateManager.getEndSessionUrl()

    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()

}
