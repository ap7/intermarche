package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.utils.empty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.rx2.asFlow

class MapProductsToCartQuantityDelegate(
    private val localShoppingCartRepository: UserShoppingCartRepository,
) {
    fun toItems(
        products: List<Product>,
    ): Flow<List<ShoppingCart.Item>> {
        return localShoppingCartRepository.changes.asFlow()
            .onStart { emit(empty()) }
            .map { mapToItems(products) }
            .distinctUntilChanged()
    }

    private fun mapToItems(
        products: List<Product>,
    ): List<ShoppingCart.Item> {
        return products.map { product ->
            localShoppingCartRepository[product.getIdProduct()].let { item ->
                ShoppingCart.Item(
                    product = product,
                    quantityIncrementCount = item?.quantityIncrementCount ?: 0,
                    acceptsSubstitution = item?.acceptsSubstitution ?: true,
                    isSynced = item?.acceptsSubstitution ?: false,
                    price = item?.price ?: product.price,
                )
            }
        }
    }
}
