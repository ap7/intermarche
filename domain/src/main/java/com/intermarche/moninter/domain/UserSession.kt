package com.intermarche.moninter.domain

import io.reactivex.Completable

interface UserSession {

    fun signIn(email: String, password: String): Completable

    fun isLoggedIn(): Boolean

    fun signOut(): Completable
}