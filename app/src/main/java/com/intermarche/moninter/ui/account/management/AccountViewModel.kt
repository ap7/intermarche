package com.intermarche.moninter.ui.account.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountWalletUseCase
import com.intermarche.moninter.domain.account.MeansOfPaymentResponse
import com.intermarche.moninter.domain.account.SignOutUseCase
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.rxkotlin.plusAssign
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

@Suppress("LongParameterList")
class AccountViewModel(
    private val userSession: UserSession,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val syncAccountInteractor: SyncAccountInteractor,
    private val accountWalletUseCase: AccountWalletUseCase,
    signOutUseCase: SignOutUseCase,
    appAuthConfiguration: AppAuthConfiguration,
    luckyCartUseCase: LuckyCartUseCase,
    tagManager: TagManager,
    tagContext: TagContext
) : SignOutViewModel(
    signOutUseCase = signOutUseCase,
    authConfig = appAuthConfiguration,
    luckyCartUseCase = luckyCartUseCase,
    tagManager = tagManager,
    tagContext = tagContext
) {

    val isConnected: Boolean
        get() = userSession.isSignedIn()

    fun onResume() {
        compositeDisposable += syncAccountInteractor.doSync()
            .subscribeOn(ItmSchedulers.io())
            .subscribe({}, Timber::e)
    }

    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()

    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()

    fun observeMeansOfPayments(): Single<MeansOfPaymentResponse> =
        accountWalletUseCase.observeMeansOfPayments()
}

@Suppress("LongParameterList")
class AccountViewModelFactory(
    private val userSession: UserSession,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val syncAccountInteractor: SyncAccountInteractor,
    private val appAuthConfiguration: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val accountWalletUseCase: AccountWalletUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val tagManager: TagManager,
    private val tagContext: TagContext
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return AccountViewModel(
            userSession,
            userProfile,
            storesManager,
            syncAccountInteractor,
            accountWalletUseCase,
            signOutUseCase,
            appAuthConfiguration,
            luckyCartUseCase,
            tagManager,
            tagContext
        ) as T
    }
}
