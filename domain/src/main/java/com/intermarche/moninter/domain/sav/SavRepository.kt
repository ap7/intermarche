package com.intermarche.moninter.domain.sav

import io.reactivex.Completable
import io.reactivex.Single

interface SavRepository {
    fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest): Completable

    fun getThemesForSav(): Single<List<SavTheme>>
}