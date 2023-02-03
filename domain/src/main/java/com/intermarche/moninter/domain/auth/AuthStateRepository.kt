package com.intermarche.moninter.domain.auth

import io.reactivex.Observable

interface AuthStateRepository {
    fun observesAuthorized(): Observable<Boolean>
    fun removeAuthState()
    fun getEndSessionUrl(): String
    fun isAuthorized(): Boolean
}
