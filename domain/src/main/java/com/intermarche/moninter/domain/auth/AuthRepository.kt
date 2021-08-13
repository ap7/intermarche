package com.intermarche.moninter.domain.auth

import io.reactivex.Single

interface AuthRepository {
    fun fetchServiceConfiguration(): Single<AuthServiceConfiguration>

    fun deleteCache()
}

data class AuthServiceConfiguration(
        val endSessionEndPoint: String?,
        val jsonValue: String
)
