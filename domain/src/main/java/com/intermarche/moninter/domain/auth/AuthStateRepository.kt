package com.intermarche.moninter.domain.auth


import io.reactivex.Observable

interface AuthStateRepository {
    fun updateServiceConfig(authServiceConfiguration: AuthServiceConfiguration)

    fun getEndSessionUrl(): String?

    fun isAuthorized(): Observable<Boolean>
    fun removeAuthState()
    fun askForAFreshToken()

}
