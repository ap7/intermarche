package com.intermarche.moninter.domain.auth


import io.reactivex.Observable

interface AuthStateRepository {

    fun getEndSessionUrl(): String?

    fun isAuthorized(): Observable<Boolean>
    fun removeAuthState()
    fun askForAFreshToken()

}
