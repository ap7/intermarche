package com.intermarche.moninter.ui.account.management

import com.google.gson.Gson
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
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

class AccountViewModel(val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       private val syncAccountInteractor: SyncAccountInteractor,
                       appAuthConfiguration: AppAuthConfiguration,
                       private val luckyCartUseCase: LuckyCartUseCase,
                       private val onlinePreferences: OnlinePreferences,
                       private val accountService: AccountService,
                       val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase,
                       signOutUseCase: SignOutUseCase,
                       tagManager: TagManager,
                       tagContext: TagContext) : SignOutViewModel(signOutUseCase = signOutUseCase, authConfig = appAuthConfiguration, luckyCartUseCase = luckyCartUseCase,  tagManager = tagManager, tagContext = tagContext) {

    companion object {
        const val PEL_NOT_CONFIGURED_ERROR_CODE = "PAYLINE_NOT_CONFIGURED"
    }

    val isConnected: Boolean
        get() = userSession.isSignedIn()

    fun onResume() {
        compositeDisposable += syncAccountInteractor.doSync()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({}, Timber::e)
    }


    fun observeAccount(): Observable<Optional<Account>> = userProfile.observeAccount()


    fun observeStoreStatus(): Observable<StoreStatus> = storesManager.observeStoreStatus()

    fun observeMeansOfPayments(): Single<MeansOfPaymentResponse> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return if (rcId.isBlank()) {
            Single.error(Throwable())
        } else accountService.getPELWalletUrl(rcId)
                .onErrorResumeNext { throwable ->
                    val exception = if (throwable is BadRequestException) {
                        Gson().fromJson(throwable.errorBody, ErrorJson::class.java)?.errors?.firstOrNull()?.code?.let {
                            if (it == PEL_NOT_CONFIGURED_ERROR_CODE) {
                                PaylineNotConfiguredException(null, throwable)
                            } else throwable
                        } ?: throwable
                    } else throwable
                    Single.error(exception)
                }
    }

}
