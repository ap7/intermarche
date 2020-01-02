package com.intermarche.moninter.ui.account.management

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.app.NeedReLoggingManager
import com.intermarche.moninter.data.advertisement.AdPartner
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

open class SignOutViewModel(private val itmConnectProvider: ItmConnectProvider, private val userSession: UserSession, private val syncAccountInteractor: SyncAccountInteractor, val authConfig: AppAuthConfiguration, var favouriteListsRepository: FavouriteListsRepository, private val adsFactory: AdsFactory) : ViewModel() {
    val endSessionUrl
        get() = itmConnectProvider.authStateManager.getEndSessionUrl()

    fun signOutObsevable(): Completable {
        return Completable.fromCallable { userSession.signOut() }.doFinally {
            syncAccountInteractor.reinitCache()
            favouriteListsRepository.dropFavouriteShoppingListsCache()
        }
    }

    @SuppressLint("CheckResult")
    fun signOut(showLogoutTabListener: () -> Unit) {
        signOutObsevable().subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               showLogoutTabListener.invoke()
                           }, { error ->
                               showLogoutTabListener.invoke()
                               Timber.w(error)
                           })
    }

    @SuppressLint("CheckResult")
    fun setShouldLoggoutBehaviorSubscriber(showLogoutTabListener: () -> Unit) {
        NeedReLoggingManager.needReLoggingBehaviorSubject
                .subscribe({
                               if (it && userSession.isSignedIn()) {
                                   signOut(showLogoutTabListener)
                                   NeedReLoggingManager.needReLoggingBehaviorSubject.onNext(false)

                               }
                           }, {
                               Timber.e(it)
                           })
    }

    fun clearLuckyCart(){
        adsFactory.clear(AdPartner.LUCKY_CART)
    }


}

class SignOutViewModelFactory(private val itmConnectProvider: ItmConnectProvider, private val userSession: UserSession, private val syncAccountInteractor: SyncAccountInteractor, private val authConfig: AppAuthConfiguration, var favouriteListsRepository: FavouriteListsRepository, val adsFactory: AdsFactory) {
    fun supply(): SignOutViewModel = SignOutViewModel(itmConnectProvider, userSession, syncAccountInteractor, authConfig = authConfig, favouriteListsRepository = favouriteListsRepository, adsFactory = adsFactory)
}

