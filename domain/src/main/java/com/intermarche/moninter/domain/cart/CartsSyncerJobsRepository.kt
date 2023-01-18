package com.intermarche.moninter.domain.cart

interface CartsSyncerJobsRepository {
    var syncer: CartsSyncerUseCase?

    suspend fun runSync(valuationNeeded: Boolean = false): Result<SynchronizedItems.FilledSynchronizedItems>

    fun notifyChange()
}
