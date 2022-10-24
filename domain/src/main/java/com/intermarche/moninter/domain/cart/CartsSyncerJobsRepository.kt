package com.intermarche.moninter.domain.cart

interface CartsSyncerJobsRepository {
    var syncer: CartsSyncerUseCase?

    suspend fun runSync()

    fun notifyChange()
}
