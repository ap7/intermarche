package com.intermarche.moninter.domain.dmp

import io.reactivex.Completable

interface DmpRepository {
    fun sendTag(uid: String, tag: String, consent: String?, grpd: Boolean): Completable
}
