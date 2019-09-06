package com.intermarche.moninter.ui.account.management

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

class AccountViewModel(val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       itmConnectProvider: ItmConnectProvider,
                       private val syncAccountInteractor: SyncAccountInteractor,
                       appAuthConfiguration: AppAuthConfiguration,
                       shoppingCart:ShoppingCart) : SignOutViewModel(itmConnectProvider, userSession, authConfig = appAuthConfiguration,shoppingCart = shoppingCart) {

    val isConnected: Boolean
        get() = userSession.isSignedIn()

    private val compositeDisposable = CompositeDisposable()

    fun onResume() {
        compositeDisposable += syncAccountInteractor.doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }


    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()


    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()

}

