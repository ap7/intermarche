package com.intermarche.moninter.domain.account

import io.reactivex.Completable

interface ItmConnectService {
    fun loadUserInfo(squashDataOnFailure: Boolean = true): Completable
}