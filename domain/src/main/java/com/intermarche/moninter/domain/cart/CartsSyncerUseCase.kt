package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

@Suppress("LongParameterList")
class CartsSyncerUseCase(
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val cartRepository: SyncingCartRepository,
    private val serverCartsRepository: ServerCartsRepository,
    cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    private val appScope: CoroutineScope,
    @Deprecated("Delete with FF isAnonymousCartEnabled")
    private val syncer: ShoppingCartSyncer,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    init {
        cartsSyncerJobsRepository.syncer = this
    }

    suspend fun synchronizeCartsWithValuation(): Result<SynchronizedItems.FilledSynchronizedItems> {
        return runSync(valuationNeeded = true)
    }

    suspend fun runSync() {
        runSync(valuationNeeded = false)
    }

    private var synchronizeJob: Job? = null
    private val waitingResults =
        mutableListOf<CompletableDeferred<Result<SynchronizedItems.FilledSynchronizedItems>>>()

    private var isOnJobNeedValuation: Boolean = false

    private suspend fun runSync(
        valuationNeeded: Boolean
    ): Result<SynchronizedItems.FilledSynchronizedItems> {
        if (!FeatureFlippingConfig.isAnonymousCartEnabled()) {
            return kotlin.runCatching { syncer.runSync().await() }.mapCatching {
                if (it !is SynchronizedItems.FilledSynchronizedItems) {
                    throw TechnicalException()
                }
                it
            }
        } else {
            val deferredResult =
                CompletableDeferred<Result<SynchronizedItems.FilledSynchronizedItems>>()

            synchronized(this) {
                synchronizeJob?.cancel()

                isOnJobNeedValuation = isOnJobNeedValuation || valuationNeeded
                waitingResults.add(deferredResult)

                synchronizeJob = doSync()
            }

            return deferredResult.await()
        }
    }

    private fun doSync() = appScope.launch(backgroundDispatcher) {
        val res = synchronizeCarts(isOnJobNeedValuation)
        synchronized(this) {
            waitingResults.forEach { it.complete(res) }
            synchronizeJob = null
            isOnJobNeedValuation = false
        }
    }

    private var lastCartId: String? = null

    private suspend fun getCartsSnapshot(rcId: String?, anonymousCartId: String?): CartSnapshot? {
        var skipSnapshotOnFirstSync = false

        if (rcId != null) {
            if (lastCartId != rcId) {
                lastCartId = rcId
                skipSnapshotOnFirstSync = true
            }
        } else if (anonymousCartId == null) {
            skipSnapshotOnFirstSync = true
        } else if (anonymousCartId != lastCartId) {
            lastCartId = anonymousCartId
            skipSnapshotOnFirstSync = true
        }
        return if (!skipSnapshotOnFirstSync) cartRepository.getCartsSnapshot() else null
    }

    private suspend fun synchronizeCarts(
        valuationNeeded: Boolean
    ): Result<SynchronizedItems.FilledSynchronizedItems> {

        val rcId = onlinePreferences.getAuthProfile()?.accountId
        val anonymousCartId = cartRepository.serverCartId?.takeIf { rcId == null }

        val store = userStoreManager.getStoreOrError().await()

        val events = cartRepository.getCartsEvents()
        val cartSnapshot = getCartsSnapshot(rcId, anonymousCartId)

        return serverCartsRepository.synchronizeCarts(
            storeId = store.id,
            rcId = rcId,
            anonymousCartId = anonymousCartId,
            valuationNeeded = valuationNeeded,
            events = events,
            cartSnapshot = cartSnapshot,
        ).map {
            cartRepository.updateCartsSnapshot(
                validatedItems = events,
                synchronizedItems = it,
                cartId = it.cartId
            )
            it
        }
    }
}
