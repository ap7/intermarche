package com.intermarche.moninter.network.account

import android.util.Base64
import com.google.gson.Gson
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.account.toAccount
import com.intermarche.moninter.data.auth.AuthProfile
import com.intermarche.moninter.network.UnauthorizedException
import com.intermarche.moninter.network.UnexpectedException
import io.reactivex.Completable
import io.reactivex.internal.operators.completable.CompletableError
import timber.log.Timber
import java.io.UnsupportedEncodingException
import java.nio.charset.Charset


interface SignInService {
    fun signIn(email: String, password: String): Completable
}

class DirectAccessSignInService(private val signInApi: SignInApi,
                                private val accountApi: AccountApi,
                                private val onlinePreferences: OnlinePreferences,
                                private val genders: List<Gender>,
                                private val countries: List<Country>,
                                private val gson: Gson) : SignInService {

    override fun signIn(email: String, password: String): Completable {
        return signInApi.signIn(email = email,
                                password = password,
                                grantType = "password",
                                clientId = "red-app",
                                clientSecret = "11fc60d8-9570-4570-bdb5-5fb1ea0b7860")
                .flatMapCompletable { token ->
                    val tokenPayload = gson.fromJson(decode(token.accessToken), AuthTokenPayload::class.java)
                    onlinePreferences.saveAuthProfile(AuthProfile(accessToken = token.accessToken, accountId = tokenPayload.accountId))
                    accountApi.getAccount(idAccount = tokenPayload.accountId)
                            .doOnSuccess { accountJson -> onlinePreferences.saveAccount(accountJson.toAccount(genders, countries)) }
                            .toCompletable()
                }
                .onErrorResumeNext { t ->
                    CompletableError(t as? UnauthorizedException ?: UnexpectedException(t))
                }
    }

    @Throws(UnsupportedEncodingException::class)
    private fun decode(JWTEncoded: String): String {
        val split = JWTEncoded.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        Timber.d("JWT_DECODED Payload : ${getJson(split[1])}")
        return getJson(split[1])

    }

    @Throws(UnsupportedEncodingException::class)
    private fun getJson(strEncoded: String): String {
        val decodedBytes = Base64.decode(strEncoded, Base64.URL_SAFE)
        return decodedBytes.toString(Charset.forName("UTF-8"))
    }
}