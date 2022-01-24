package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.hasPicnicLotProducts
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class QuantityUpdateUseCase(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val userSession: UserSession,
    private val syncer: ShoppingCartSyncer
) {

    suspend fun addToCart(
        product: Product,
        toAddQuantity: Int
    ) {
        addToCartNoSync(product, toAddQuantity)
        syncCart()
    }

    suspend fun addAllToCart(items: Collection<Pair<Product, Int>>) {
        items.forEach { (product, toAddQuantity) ->
            addToCartNoSync(product, toAddQuantity)
        }
        syncCart()
    }

    suspend fun addToCartNoSync(
        product: Product,
        toAddQuantity: Int
    ) {
        if (product.hasPicnicLotProducts()) {
            addLotProductIntoCart(product, toAddQuantity)
        } else internalAddToCart(product, toAddQuantity)
    }

    private suspend fun addLotProductIntoCart(
        product: Product,
        toAddQuantity: Int
    ) {

        // Update in local repository of product batch "lot"
        val productInCartIndex = shoppingCartRepository.lotListProducts.indexOfFirst {
            it.productId == product.idProduit
        }

        val lotProductItem = SynchronizedItems.LotProductItem(
            toAddQuantity +
                (shoppingCartRepository.lotListProducts.getOrNull(productInCartIndex)?.quantity ?: 0),
            product.idProduit,
            product.typeLot ?: Product.LotType.PICNIC
        )

        if (productInCartIndex != -1) {
            shoppingCartRepository.lotListProducts.set(productInCartIndex, lotProductItem)
        } else {
            shoppingCartRepository.lotListProducts.add(lotProductItem)
        }

        product.productsLotList?.map { lotProduct ->
            lotProduct.lotItemQuantity?.let { quantityByBatch ->
                internalAddToCart(
                    lotProduct,
                    toAddQuantity * quantityByBatch
                )
            }
        }
    }

    private suspend fun internalAddToCart(
        product: Product,
        toAddQuantity: Int
    ) {
        return suspendCancellableCoroutine { continuation ->
            if (product.isMarketPlace && product.itemId != null)
                shoppingCartRepository.addMkpProductToCart(
                    product = product,
                    offerId = product.itemId,
                    quantityDiff = toAddQuantity,
                    onSuccess = { continuation.resume(Unit) },
                    isUserConnected = userSession.isSignedIn()
                )

            else
                shoppingCartRepository.addProductToCart(product, toAddQuantity) {
                    continuation.resume(Unit)
                }
        }
    }

    private fun syncCart() {
        syncer.notifyChange()
    }
}
