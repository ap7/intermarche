package com.intermarche.moninter.domain.account

import io.reactivex.Completable

interface EmailActivationService {
    suspend fun activateEmail(token: String): Result<Unit>
    fun requestNewActivationToken(email: String): Completable
    suspend fun requestNewActivationLink(email: String): Result<Unit>
}
