package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Completable
import kotlinx.coroutines.rx2.await

class MergeCartsOnAuthUseCase(
    private val shoppingCartRepository: ShoppingCartRepository,
    private val serverCartsRepository: ServerCartsRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository
) {
    enum class MergeOptions { FUSION, KEEP_LOCAL, KEEP_REMOTE }

    @Deprecated("Delete with FF isAnonymousCartEnable")
    fun isLocalCartEmpty() = shoppingCartRepository.getAll(ALL).isEmpty()

    @Deprecated("Delete with FF isAnonymousCartEnable")
    fun deleteLocalCartAndEvents(): Completable {
        return shoppingCartRepository.drop()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
    }

    @Deprecated("Delete with FF isAnonymousCartEnable")
    fun deleteRemoteCartAfterLogin() {
        shoppingCartRepository.markDeleteRemoteCartOnNextSync()
    }

    @Deprecated("Delete with FF isAnonymousCartEnable")
    fun syncCarts() {
        cartsSyncerJobsRepository.notifyChange()
    }

    data class MergeCartsInfos(
        val anonymousCartsAmount: Double,
        val anonymousCartsItemsCount: Int,
        val connectedCartsAmount: Double,
        val connectedCartsItemsCount: Int
    )

    suspend fun shouldAskForMergeChoice(): MergeCartsInfos? {
        val anonymousCartsAmount = shoppingCartRepository.snapshot?.price ?: 0.0
        val mergeInfos = if (
            shoppingCartRepository.serverCartId == null ||
            anonymousCartsAmount == 0.0
        ) null
        else getConnectedCarts()?.takeIf { it.amount != 0.0 }?.let {
            MergeCartsInfos(
                anonymousCartsAmount = anonymousCartsAmount,
                anonymousCartsItemsCount = shoppingCartRepository.getTotalItems(),
                connectedCartsAmount = it.amount,
                connectedCartsItemsCount = it.itemsCount
            )
        }

        if (mergeInfos == null) {
            keepAllCarts()
        }
        return mergeInfos
    }

    private suspend fun getConnectedCarts(): SynchronizedItems.FilledSynchronizedItems? {
        return runSuspendCatching {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
                ?: return null
            val store = userStoreManager.getStoreOrError().await()

            serverCartsRepository.getCarts(
                storeId = store.id,
                rcId = rcId,
                anonymousCartId = null
            ).getOrNull()
        }.getOrNull()
    }

    suspend fun continueWithAnonymousCart() {
        doMergeCarts(keepAuthenticatedCarts = false)
    }

    suspend fun continueWithConnectedCart() {
        shoppingCartRepository.serverCartId?.let {
            serverCartsRepository.deleteAnonymousCarts(anonymousCartId = it)
        }
        getConnectedCarts()?.let {
            shoppingCartRepository.updateCartsSnapshot(
                validatedItems = emptyList(),
                synchronizedItems = it,
                cartId = it.cartId
            )
        }
    }

    suspend fun keepAllCarts() {
        val anonymousCartId = shoppingCartRepository.serverCartId
        if (anonymousCartId == null) {
            continueWithConnectedCart()
        } else {
            doMergeCarts(keepAuthenticatedCarts = true)
        }
    }

    private suspend fun doMergeCarts(keepAuthenticatedCarts: Boolean) {
        runSuspendCatching {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
                ?: return
            val store = userStoreManager.getStoreOrError().await()
            val anonymousCartId = shoppingCartRepository.serverCartId
                ?: return

            serverCartsRepository.merge(
                storeId = store.id,
                rcId = rcId,
                anonymousCartId = anonymousCartId,
                keepAuthenticatedCarts = keepAuthenticatedCarts
            ).map {
                shoppingCartRepository.updateCartsSnapshot(
                    validatedItems = emptyList(),
                    synchronizedItems = it,
                    cartId = it.cartId
                )
            }
        }
    }
}
