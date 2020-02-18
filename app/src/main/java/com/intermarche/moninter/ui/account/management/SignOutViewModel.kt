package com.intermarche.moninter.ui.account.management

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import com.dynatrace.android.agent.Dynatrace
import com.intermarche.moninter.app.NeedReLoggingManager
import com.intermarche.moninter.data.advertisement.AdPartner
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.Completable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

open class SignOutViewModel(private val itmConnectProvider: ItmConnectProvider, private val userSession: UserSession, private val syncAccountInteractor: SyncAccountInteractor, val authConfig: AppAuthConfiguration, var favouriteListsRepository: FavouriteListsRepository, private val adsFactory: AdsFactory, val onlinePreferences: OnlinePreferences, val localPreferences: LocalPreferences, private var showLogoutTabListener: (() -> Unit)? = null) : ViewModel() {
    val endSessionUrl
        get() = itmConnectProvider.authStateManager.getEndSessionUrl()

    fun signOutObsevable(): Completable {
        return Completable.fromCallable { userSession.signOut() }.doFinally {
            syncAccountInteractor.reinitCache()
            favouriteListsRepository.dropFavouriteShoppingListsCache()
            adsFactory.clear(AdPartner.LUCKY_CART)
            localPreferences.removeLSCardActivationDate()
        }
    }

    val compositeDisposable = CompositeDisposable()

    init {

        compositeDisposable += NeedReLoggingManager.needReLoggingBehaviorSubject
                .subscribe({
                    if (it.first && userSession.isSignedIn()) {
                        doSignOut()
                        val rcId = onlinePreferences.getAuthProfile()?.accountId
                        //Set Dynatrace user id
                        Dynatrace.identifyUser(rcId)
                        CrashlyticsExceptionReporter.reportNotFatalException(Throwable(), "Session expirée rcId : $rcId traceId : ${it.second}")
                        NeedReLoggingManager.needReLoggingBehaviorSubject.onNext(Pair(false, null))
                    }
                }, {
                    Timber.e(it)
                })

    }


    @SuppressLint("CheckResult")
    private fun doSignOut() {
        signOutObsevable().subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    showLogoutTabListener?.invoke()
                }, { error ->
                    showLogoutTabListener?.invoke()
                    Timber.w(error)
                })
    }


    override fun onCleared() {
        super.onCleared()
        showLogoutTabListener = null
        compositeDisposable.dispose()
    }

}

class SignOutViewModelFactory(private val itmConnectProvider: ItmConnectProvider, private val userSession: UserSession, private val syncAccountInteractor: SyncAccountInteractor, private val authConfig: AppAuthConfiguration, var favouriteListsRepository: FavouriteListsRepository, val adsFactory: AdsFactory, val onlinePreferences: OnlinePreferences, val localPreferences: LocalPreferences) {
    fun supply(showLogoutTabListener: (() -> Unit)?): SignOutViewModel = SignOutViewModel(itmConnectProvider, userSession, syncAccountInteractor, authConfig = authConfig, favouriteListsRepository = favouriteListsRepository, adsFactory = adsFactory, onlinePreferences = onlinePreferences, localPreferences = localPreferences, showLogoutTabListener = showLogoutTabListener)
}

