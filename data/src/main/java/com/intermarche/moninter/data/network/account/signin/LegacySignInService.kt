package com.intermarche.moninter.data.network.account.signin

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.AuthTokenJson
import com.intermarche.moninter.data.network.account.decodeJwt
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import io.reactivex.Completable

interface LegacySignInService {
    fun signIn(email: String?, password: String?): Completable
}

class DirectAccessSignInService(
    private val signInApi: SignInApi,
    private val accountService: AccountService,
    private val onlinePreferences: OnlinePreferences,
    private val gson: Gson
) : LegacySignInService {

    override fun signIn(email: String?, password: String?): Completable {
        return signInApi.signIn(
            email = email!!,
            password = password!!,
            grantType = "password",
            clientId = "red-mobile"
        )
            .map { token ->
                token.accessToken to gson.fromJson(
                    token.accessToken.decodeJwt(),
                    AuthTokenJson::class.java
                ).accountId
            }
            .doOnSuccess { (accessToken, accountId) ->
                onlinePreferences.saveAuthProfile(
                    AuthProfile(
                        accessToken,
                        accountId
                    )
                )
            }
            .flatMap { (_, accountId) -> accountService.fetchAccount(accountId) }
            .doOnError { onlinePreferences.removeAuthProfile() }
            .ignoreElement()
    }
}
