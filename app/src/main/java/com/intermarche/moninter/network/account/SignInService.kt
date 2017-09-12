package com.intermarche.moninter.network.account

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.network.UnauthorizedException
import io.reactivex.Completable
import io.reactivex.internal.operators.completable.CompletableError

interface SignInService {
    fun signIn(email: String, password: String): Completable
}

class NetworkSignInService(private val signInApi: SignInApi, private val userPreferences: UserPreferences) : SignInService {

    override fun signIn(email: String, password: String): Completable {
        return signInApi.signIn(email = email,
                                password = password,
                                grantType = "password",
                                clientId = "red-app",
                                clientSecret = "11fc60d8-9570-4570-bdb5-5fb1ea0b7860").doOnSuccess(userPreferences::saveToken)
                .toCompletable()
                .onErrorResumeNext { t ->
                    when (t) {
                        is UnauthorizedException -> {
                            try {
                                Completable.error(Gson().fromJson(t.body.charStream(), UnauthorizedException::class.java))
                            } catch (e: Exception) {
                                CompletableError(UnexpectedSignInException())
                            }
                        }
                        else -> CompletableError(UnexpectedSignInException())
                    }
                }
    }
}

data class AuthToken(@SerializedName("access_token") val accessToken: String,
                     @SerializedName("expires_in") val expiresIn: Int,
                     @SerializedName("refresh_expires_in") val refreshExpiresIn: Int,
                     @SerializedName("refresh_token") val refreshToken: String)


class UnexpectedSignInException : Exception()
