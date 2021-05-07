package com.intermarche.moninter.domain.auth

import io.reactivex.Observable
import io.reactivex.Single

interface AuthRepository {
    fun fetchServiceConfiguration(): Single<AuthServiceConfiguration>
}

data class AuthServiceConfiguration(
        val endSessionEndPoint: String?,
        val jsonValue: String
)