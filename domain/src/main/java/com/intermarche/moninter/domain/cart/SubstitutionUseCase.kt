package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class SubstitutionUseCase(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository,
) {

    suspend fun updateSubstitutionStatuses(
        cartSubstitution: Boolean,
        productIdToSubstitutionStatus: Map<Product, Boolean>,
    ) {
        val currentCartSubstitution = shoppingCartRepository.cartSubstitution

        val toUpdate = if (currentCartSubstitution != cartSubstitution) {
            internalUpdateCartSubstitution(cartSubstitution)
            productIdToSubstitutionStatus.entries.filter { it.value != cartSubstitution }
        } else {
            productIdToSubstitutionStatus.entries.filter { (product, acceptSubstitution) ->
                shoppingCartRepository.get(product.itemId ?: product.idProduit)
                    ?.acceptsSubstitution != acceptSubstitution
            }
        }

        toUpdate.forEach { (product, substitutable) ->
            internalUpdateSubstitution(product, substitutable)
        }

        cartsSyncerJobsRepository.runSync()
    }

    suspend fun updateCartSubstitution(accepts: Boolean) {
        internalUpdateCartSubstitution(accepts)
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
