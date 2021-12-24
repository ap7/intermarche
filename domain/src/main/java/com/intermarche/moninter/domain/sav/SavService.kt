package com.intermarche.moninter.domain.sav

import io.reactivex.Completable

interface SavService {
    fun sendMessageToSav(objet: String, message: String, commandNumber: String?): Completable
}
