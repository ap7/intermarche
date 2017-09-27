package com.intermarche.moninter.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.OnlinePreferences
import com.intermarche.moninter.network.UnauthorizedException
import io.reactivex.Completable
import io.reactivex.internal.operators.completable.CompletableError

interface SignInService {
    fun signIn(email: String, password: String): Completable
}

class DirectAccessSignInService(private val signInApi: SignInApi, private val userPreferences: OnlinePreferences, private val gson: Gson) : SignInService {

    override fun signIn(email: String, password: String): Completable {
        return signInApi.signIn(email = email,
                                password = password,
                                grantType = "password",
                                clientId = "red-app",
                                clientSecret = "11fc60d8-9570-4570-bdb5-5fb1ea0b7860")
                .doOnSuccess(userPreferences::saveToken)
                .toCompletable()
                .onErrorResumeNext { t ->
                    when (t) {
                        is UnauthorizedException -> {
                            try {
                                Completable.error(gson.fromJson(t.body.charStream(), UnauthorizedException::class.java))
                            } catch (e: Exception) {
                                CompletableError(UnexpectedSignInException())
                            }
                        }
                        else -> CompletableError(UnexpectedSignInException())
                    }
                }
    }
}

class UnexpectedSignInException : Exception()
