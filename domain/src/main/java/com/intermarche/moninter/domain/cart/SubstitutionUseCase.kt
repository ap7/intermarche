package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import kotlin.coroutines.resume
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.suspendCancellableCoroutine

class SubstitutionUseCase(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val syncer: ShoppingCartSyncer,
) {

    suspend fun updateSubstitutionStatuses(
        cartSubstitution: Boolean,
        productIdToSubstitutionStatus: Map<Product, Boolean>
    ) {
        val currentCartSubtitution = shoppingCartRepository.snapshot?.acceptSubstitution ?: true

        if (currentCartSubtitution != cartSubstitution) {
            internalUpdateCartSubstitution(cartSubstitution)
            // Sync before, otherwise items-specific choice may be overriden
            syncer.forceSyncNowBlocking(false).await()
        }

        productIdToSubstitutionStatus.entries.forEach { (product, substitutable) ->
            internalUpdateSubstitution(product, substitutable)
        }
        syncer.notifyChange()
    }

    private suspend fun internalUpdateCartSubstitution(substitutable: Boolean) {
        return suspendCancellableCoroutine { continuation ->
            shoppingCartRepository.updateCartSubstitution(substitutable) {
                continuation.resume(Unit)
            }
        }
    }

    private suspend fun internalUpdateSubstitution(product: Product, substitutable: Boolean) {
        return suspendCancellableCoroutine { continuation ->
            shoppingCartRepository.updateSubstitution(product, substitutable) {
                continuation.resume(Unit)
            }
        }
    }
}
