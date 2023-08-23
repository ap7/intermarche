package com.intermarche.moninter.domain.stickers

import io.reactivex.Completable
import io.reactivex.Single

interface StickersOperationsRepository {
    fun getOperations(): Single<List<StickersOperation>>

    fun shareStickers(
        operationCode: String,
        senderCardNumber: String,
        recipientCardNumber: String,
        stickersQty: Int,
        recipientOptIn: Boolean,
    ): Completable
}
