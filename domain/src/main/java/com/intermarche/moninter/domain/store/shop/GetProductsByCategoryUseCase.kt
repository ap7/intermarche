package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single


class GetProductsByCategoryUseCase(private val shopRepository: ShopRepository,
                                   private val storesManager: UserStoresManager) {

    fun execute(shop: Shop, query: Query): Single<ProductList> {
        return if (query.shopCategory?.categoryId == DEFAULT_CATEGORY_ID) Single.just(shop.defaultCategoryProducts.toProductList())
        else storesManager.getStoreOrError()
                .flatMap {
                    shopRepository.getProductsByCategory(it.id, query)
                }
    }
}

private const val DEFAULT_CATEGORY_ID = "-1"
private fun List<Product>.toProductList() = ProductList(size, 1, 1, this, emptyList())
