package com.intermarche.moninter.domain.auth

import io.reactivex.Observable

interface AuthStateRepository {
    fun isAuthorized(): Observable<Boolean>
    fun removeAuthState()
    fun getEndSessionUrl(): String
}
