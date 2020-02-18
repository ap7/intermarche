package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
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
                       favouriteListsRepository: FavouriteListsRepository,
                       adsFactory: AdsFactory,
                       onlinePreferences: OnlinePreferences,
                       localPreferences: LocalPreferences) : SignOutViewModel(itmConnectProvider, userSession, authConfig = appAuthConfiguration, syncAccountInteractor = syncAccountInteractor, favouriteListsRepository = favouriteListsRepository, adsFactory = adsFactory, onlinePreferences = onlinePreferences, localPreferences = localPreferences) {

    val isConnected: Boolean
        get() = userSession.isSignedIn()


    fun onResume() {
        compositeDisposable += syncAccountInteractor.doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }


    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()


    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()

}

