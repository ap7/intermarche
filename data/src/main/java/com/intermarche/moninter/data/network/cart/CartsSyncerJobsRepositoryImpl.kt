package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.domain.cart.CartsSyncerJobsRepository
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartsSyncerJobsRepositoryImpl(
    private val appScope: CoroutineScope,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CartsSyncerJobsRepository {

    override var syncer: CartsSyncerUseCase? = null

    override suspend fun runSync() {
        withContext(backgroundDispatcher) {
            syncer?.runSync()
        }
    }

    override fun notifyChange() {
        appScope.launch { runSync() }
    }
}
