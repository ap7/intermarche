package com.intermarche.moninter.domain.account

import io.reactivex.Completable

interface EmailActivationService {
    fun activateEmail(token: String): Completable
    fun requestNewActivationToken(email: String): Completable
}
