package com.intermarche.moninter.ui.account.management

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
import com.intermarche.moninter.domain.cart.CheckCartBeforeAuthUseCase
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
    val userSession: UserSession,
    private val userProfile: UserProfile,
    private val storesManager: UserStoresManager,
    private val syncAccountInteractor: SyncAccountInteractor,
    appAuthConfiguration: AppAuthConfiguration,
    private val luckyCartUseCase: LuckyCartUseCase,
    private val accountWalletUseCase: AccountWalletUseCase,
    val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase,
    signOutUseCase: SignOutUseCase,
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
