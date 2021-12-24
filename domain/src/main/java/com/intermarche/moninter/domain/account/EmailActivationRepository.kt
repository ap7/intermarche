package com.intermarche.moninter.domain.account

import io.reactivex.Completable

interface EmailActivationRepository {
    fun emailActivation(token: String): Completable
    fun requestNewActivationToken(email: String): Completable
}
