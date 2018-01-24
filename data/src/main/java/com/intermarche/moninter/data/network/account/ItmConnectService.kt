package com.intermarche.moninter.data.network.account

import android.util.Base64
import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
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

class ItmConnectService(private val accountService: AccountService,
                        private val storeApi: StoreApi,
                        private val onlinePreferences: OnlinePreferences,
                        private val userProfile: UserProfile,
                        private val gson: Gson,
                        private val authStateManager: AuthStateManager) {


    fun loadUserInfo(): Completable {
        val accountId = gson.fromJson(decode(authStateManager.currentState.accessToken!!), AuthTokenJson::class.java).accountId
        return accountService.getAccount(accountId)
                .doOnSuccess { account ->
                    onlinePreferences.saveAccount(account)
                    onlinePreferences.saveAuthProfile(AuthProfile(authStateManager.currentState.accessToken!!, accountId))
                }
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