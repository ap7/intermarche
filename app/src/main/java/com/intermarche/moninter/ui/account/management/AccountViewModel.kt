package com.intermarche.moninter.ui.account.management

import com.google.gson.Gson
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.PaylineNotConfiguredException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.MeansOfPaymentResponse
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.auth.ManageAuthUseCase
import com.intermarche.moninter.domain.cart.CheckCartBeforeAuthUseCase
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single
import net.openid.appauth.AppAuthConfiguration
import timber.log.Timber

class AccountViewModel(val userSession: UserSession,
                       private val userProfile: UserProfile,
                       private val storesManager: UserStoresManager,
                       manageAuthUseCase: ManageAuthUseCase,
                       private val syncAccountInteractor: SyncAccountInteractor,
                       appAuthConfiguration: AppAuthConfiguration,
                       favouriteListsRepository: FavouriteListsRepository,
                       adsFactory: AdsFactory,
                       onlinePreferences: OnlinePreferences,
                       localPreferences: LocalPreferences,
                       private val accountService: AccountService,
                       val checkCartBeforeAuthUseCase: CheckCartBeforeAuthUseCase) : SignOutViewModel(manageAuthUseCase, userSession, authConfig = appAuthConfiguration, syncAccountInteractor = syncAccountInteractor, favouriteListsRepository = favouriteListsRepository, adsFactory = adsFactory, onlinePreferences = onlinePreferences, localPreferences = localPreferences) {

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
