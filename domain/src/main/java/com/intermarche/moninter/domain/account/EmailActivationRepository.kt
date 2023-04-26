package com.intermarche.moninter.domain.account

import io.reactivex.Completable

interface EmailActivationRepository {
    suspend fun emailActivation(token: String): Result<Unit>
    fun requestNewActivationToken(email: String): Completable
    suspend fun requestNewActivationLink(email: String): Result<Unit>
}
