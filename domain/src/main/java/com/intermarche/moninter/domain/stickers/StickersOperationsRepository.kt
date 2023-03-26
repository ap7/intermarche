package com.intermarche.moninter.domain.stickers

import io.reactivex.Single

interface StickersOperationsRepository {
    fun getOperations(): Single<List<StickersOperation>>
}
