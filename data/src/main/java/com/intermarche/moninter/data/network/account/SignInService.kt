package com.intermarche.moninter.data.network.account

import android.util.Base64
import com.google.gson.Gson
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toStore
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.auth.AuthProfile
import io.reactivex.Completable
import timber.log.Timber
import java.io.UnsupportedEncodingException
import java.nio.charset.Charset


interface SignInService {
    fun signIn(email: String, password: String): Completable
}

class DirectAccessSignInService(private val signInApi: SignInApi,
                                private val accountApi: AccountApi,
                                private val storeApi: StoreApi,
                                private val onlinePreferences: OnlinePreferences,
                                private val userProfile: UserProfile,
                                private val genders: List<Gender>,
                                private val countries: List<Country>,
                                private val gson: Gson) : SignInService {

    override fun signIn(email: String, password: String): Completable {
        return signInApi.signIn(email = email, password = password, grantType = "password", clientId = "red-mobile")
                .map { token -> token.accessToken to gson.fromJson(decode(token.accessToken), AuthTokenPayload::class.java).accountId }
                .doOnSuccess { (accessToken, accountId) -> onlinePreferences.saveAuthProfile(AuthProfile(accessToken, accountId)) }
                .flatMap { (_, accountId) -> accountApi.getAccount(accountId).map { it.toAccount(genders, countries) } }
                .doOnSuccess { account -> onlinePreferences.saveAccount(account) }
                .flatMap { onlineAccount -> storeApi.storeDetails(onlineAccount.storeId!!).map { it.toStore() } }
                .doOnSuccess { store -> userProfile.saveDriveStore(store) }
                .doOnError { onlinePreferences.removeAuthProfile() }
                .toCompletable()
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