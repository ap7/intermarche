package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Completable
import kotlinx.coroutines.rx2.await

@Suppress("TooManyFunctions")
class MergeCartsOnAuthUseCase(
    private val shoppingCartRepository: ShoppingCartRepository,
    private val serverCartsRepository: ServerCartsRepository,
    private val userStoreManager: UserStoresManager,
    private val onlinePreferences: OnlinePreferences,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository,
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
        val connectedCartsItemsCount: Int,
    )

    suspend fun shouldAskForMergeChoice(): MergeCartsInfos? {
        val anonymousCartsAmount = shoppingCartRepository.snapshot?.price ?: 0.0
        val connectedCarts = getConnectedCarts(shoppingCartRepository.snapshot)
        val isSameCarts = shoppingCartRepository.snapshot?.price == connectedCarts?.amount &&
            shoppingCartRepository.snapshot?.syncedItems?.map { it.productId }?.toSortedSet() ==
            connectedCarts?.carts?.flatMap { it.items.map { item -> item.product.idProduit } }?.toSortedSet()

        return when {
            anonymousCartsAmount == 0.0 || isSameCarts -> {
                connectedCarts?.let { applyConnectedCart(it) }
                null
            }
            connectedCarts == null || connectedCarts.amount == 0.0 -> {
                keepAllCarts()
                null
            }
            else -> MergeCartsInfos(
                anonymousCartsAmount = anonymousCartsAmount,
                anonymousCartsItemsCount = shoppingCartRepository.getTotalItems(),
                connectedCartsAmount = connectedCarts.amount,
                connectedCartsItemsCount = connectedCarts.itemsCount,
            )
        }
    }

    private suspend fun getConnectedCarts(cartSnapshot: CartSnapshot?): SynchronizedItems.FilledSynchronizedItems? {
        return runSuspendCatching {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
                ?: return null
            val store = userStoreManager.getStoreOrError().await()

            serverCartsRepository.getCarts(
                storeId = store.id,
                rcId = rcId,
                anonymousCartId = shoppingCartRepository.anonymousCartId,
                cartSnapshot = cartSnapshot,
            ).getOrNull()
        }.getOrNull()
    }

    private suspend fun applyConnectedCart(carts: SynchronizedItems.FilledSynchronizedItems) {
        shoppingCartRepository.updateCartsSnapshot(
            validatedItems = emptyList(),
            synchronizedItems = carts,
            cartId = carts.cartId,
            anonymousCartId = null,
        )
    }

    suspend fun continueWithAnonymousCart() {
        doMergeCarts(keepAuthenticatedCarts = false)
    }

    suspend fun continueWithConnectedCart() {
        shoppingCartRepository.anonymousCartId?.let {
            serverCartsRepository.deleteAnonymousCarts(anonymousCartId = it)
        }
        getConnectedCarts(shoppingCartRepository.snapshot)?.let { applyConnectedCart(it) }
    }

    suspend fun keepAllCarts() {
        val anonymousCartId = shoppingCartRepository.anonymousCartId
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
            val anonymousCartId = shoppingCartRepository.anonymousCartId
                ?: return

            serverCartsRepository.merge(
                storeId = store.id,
                rcId = rcId,
                anonymousCartId = anonymousCartId,
                keepAuthenticatedCarts = keepAuthenticatedCarts,
            ).map {
                shoppingCartRepository.updateCartsSnapshot(
                    validatedItems = emptyList(),
                    synchronizedItems = it,
                    cartId = it.cartId,
                    anonymousCartId = null,
                )
            }
        }
    }
}
