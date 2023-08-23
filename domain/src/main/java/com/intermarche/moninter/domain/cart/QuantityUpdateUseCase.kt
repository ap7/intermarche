package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.hasPicnicLotProducts
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class QuantityUpdateUseCase(
    private val shoppingCartRepository: UserShoppingCartRepository,
    private val userSession: UserSession,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository,
) {
    companion object {
        const val MAXIMUM_ITM_PRODUCTS_COUNT = 244
    }

    suspend fun addToCart(
        product: Product,
        toAddQuantity: Int,
        offerId: String? = null, // to force an itemId different from the default one.
    ) {
        val productToAdd = offerId?.let { product.copy(itemId = it) } ?: product
        addToCartNoSync(productToAdd, toAddQuantity)
        cartsSyncerJobsRepository.runSync()
    }

    suspend fun addAllToCart(items: Collection<Pair<Product, Int>>) {
        addAllToCartNoSync(items)
        cartsSyncerJobsRepository.runSync()
    }

    suspend fun addToCartNoSync(
        product: Product,
        toAddQuantity: Int,
    ) {
        if (product.hasPicnicLotProducts()) {
            addLotProductIntoCart(product, toAddQuantity)
        } else {
            internalAddToCart(product, toAddQuantity)
        }
    }

    suspend fun addAllToCartNoSync(items: Collection<Pair<Product, Int>>) {
        items.forEach { (product, toAddQuantity) ->
            addToCartNoSync(product, toAddQuantity)
        }
    }

    suspend fun removeItemFromCart(itemId: String?) {
        itemId?.let {
            shoppingCartRepository[itemId]?.let { item ->
                addToCart(item.product, -item.quantityIncrementCount)
            }
        }
    }

    fun willITMProductCountExceed(product: Product): Boolean {
        if (product.isMarketPlace) {
            return false
        }
        val items = shoppingCartRepository.getAll(CartType.ITM)
        return if (items.any { it.product.idProduit == product.idProduit }) {
            items.size > MAXIMUM_ITM_PRODUCTS_COUNT
        } else {
            items.size + 1 > MAXIMUM_ITM_PRODUCTS_COUNT
        }
    }

    fun getShoppingCartItemQuantity(product: Product, offerId: String? = null): Int? {
        return shoppingCartRepository.lotListProducts
            .firstOrNull { product.idProduit == it.productId }?.quantity
            ?: (offerId ?: product.itemId)?.let { shoppingCartRepository[it] }?.quantityIncrementCount
    }

    private suspend fun addLotProductIntoCart(
        product: Product,
        toAddQuantity: Int,
    ) {
        // Update in local repository of product batch "lot"
        val productInCartIndex = shoppingCartRepository.lotListProducts.indexOfFirst {
            it.productId == product.idProduit
        }

        val lotProductItem = SynchronizedItems.LotProductItem(
            toAddQuantity +
                (shoppingCartRepository.lotListProducts.getOrNull(productInCartIndex)?.quantity ?: 0),
            product.idProduit,
            product.typeLot ?: Product.LotType.PICNIC,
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
                    toAddQuantity * quantityByBatch,
                )
            }
        }
    }

    private suspend fun internalAddToCart(
        product: Product,
        toAddQuantity: Int,
    ) {
        shoppingCartRepository.addToCartEvent.emit(product to toAddQuantity)
        return suspendCancellableCoroutine { continuation ->
            if (product.isMarketPlace && product.itemId != null) {
                shoppingCartRepository.addMkpProductToCart(
                    product = product,
                    offerId = product.itemId,
                    quantityDiff = toAddQuantity,
                    onSuccess = { continuation.resume(Unit) },
                    isUserConnected = userSession.isSignedIn(),
                )
            } else {
                shoppingCartRepository.addProductToCart(product, toAddQuantity) {
                    continuation.resume(Unit)
                }
            }
        }
    }
}
