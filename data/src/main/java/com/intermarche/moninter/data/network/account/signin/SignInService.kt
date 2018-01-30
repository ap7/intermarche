package com.intermarche.moninter.data.network.account.signin

import android.util.Base64
import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.AuthTokenJson
import com.intermarche.moninter.data.network.account.decodeJwt
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toStore
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import io.reactivex.Completable
import timber.log.Timber
import java.io.UnsupportedEncodingException
import java.nio.charset.Charset


interface SignInService {
    fun signIn(email: String?, password: String?): Completable
}

class DirectAccessSignInService(private val signInApi: SignInApi,
                                private val accountService: AccountService,
                                private val storeApi: StoreApi,
                                private val onlinePreferences: OnlinePreferences,
                                private val userProfile: UserProfile,
                                private val gson: Gson) : SignInService {

    override fun signIn(email: String?, password: String?): Completable {
        return signInApi.signIn(email = email!!, password = password!!, grantType = "password", clientId = "red-mobile")
                .map { token -> token.accessToken to gson.fromJson(token.accessToken.decodeJwt(), AuthTokenJson::class.java).accountId }
                .doOnSuccess { (accessToken, accountId) -> onlinePreferences.saveAuthProfile(AuthProfile(accessToken, accountId)) }
                .flatMap { (_, accountId) -> accountService.getAccount(accountId) }
                .doOnSuccess { account -> onlinePreferences.saveAccount(account) }
                .flatMap { onlineAccount -> storeApi.storeDetails(onlineAccount.storeId!!).map { it.toStore() } }
                .doOnSuccess { store -> userProfile.saveDriveStore(store) }
                .doOnError { onlinePreferences.removeAuthProfile() }
                .toCompletable()
    }
}