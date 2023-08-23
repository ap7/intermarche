package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.TechnicalException
import com.intermarche.moninter.domain.account.isAccountIncomplete
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CancellationException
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
    private val exceptionReporter: ExceptionReporter,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    init {
        cartsSyncerJobsRepository.syncer = this
    }

    private var synchronizeJob: Job? = null
    private val waitingResults =
        mutableListOf<CompletableDeferred<Result<SynchronizedItems.FilledSynchronizedItems>>>()

    private var isOnJobNeedValuation: Boolean = false

    suspend fun runSync(
        valuationNeeded: Boolean,
    ): Result<SynchronizedItems.FilledSynchronizedItems> {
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

    private fun doSync() = appScope.launch(backgroundDispatcher) {
        val res = if (FeatureFlippingConfig.isAnonymousCartEnabled()) {
            synchronizeCarts(isOnJobNeedValuation)
        } else {
            syncer.valorizationNeeded.onNext(isOnJobNeedValuation)
            runSuspendCatching { syncer.runSync().await() }.mapCatching {
                syncer.valorizationNeeded.onNext(false)
                if (it !is SynchronizedItems.FilledSynchronizedItems) {
                    throw TechnicalException()
                }
                it
            }
        }

        res.onFailure {
            if (it !is CancellationException) {
                exceptionReporter.reportException(it, "Error synchronizeCart")
            }
        }
        synchronized(this) {
            waitingResults.forEach { it.complete(res) }
            synchronizeJob = null
            isOnJobNeedValuation = false
        }
    }

    private var lastCartId: String? = null

    private suspend fun getCartsSnapshot(rcId: String?): CartSnapshot? {
        return if (rcId == lastCartId) {
            cartRepository.getCartsSnapshot()
        } else {
            lastCartId = rcId
            null
        }
    }

    private suspend fun synchronizeCarts(
        valuationNeeded: Boolean,
        isRedo: Boolean = false,
    ): Result<SynchronizedItems.FilledSynchronizedItems> = runSuspendCatching {
        val isAccountIncomplete = onlinePreferences.getAccount()?.isAccountIncomplete() ?: false
        if (isAccountIncomplete) {
            throw SocialAccountIncompleteException()
        }
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        val isAnonymous = rcId == null
        val anonymousCartId = cartRepository.anonymousCartId?.takeIf { isAnonymous }

        val store = userStoreManager.getStoreOrError().await()

        val events = cartRepository.getCartsEvents()
        val cartSnapshot = getCartsSnapshot(rcId)

        serverCartsRepository.synchronizeCarts(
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
                cartId = it.cartId,
                anonymousCartId = it.cartId.takeIf { isAnonymous },
            ).getOrThrow()
            it
        }.recover { throwable ->
            if (throwable is UnknownCartIdException && !isRedo) {
                cartRepository.clearCartsSnapshot()
                synchronizeCarts(valuationNeeded = valuationNeeded, isRedo = true).getOrThrow()
            } else {
                throw throwable
            }
        }.getOrThrow()
    }
}

class SocialAccountIncompleteException : Exception()
