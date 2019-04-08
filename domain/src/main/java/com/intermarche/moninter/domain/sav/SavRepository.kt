package com.intermarche.moninter.domain.sav

import io.reactivex.Completable

interface SavRepository {
    fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest): Completable
}