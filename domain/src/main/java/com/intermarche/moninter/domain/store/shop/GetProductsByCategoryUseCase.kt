package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single


class GetProductsByCategoryUseCase(private val shopRepository: ShopRepository,
                                   private val storesManager: UserStoresManager) {

    fun execute(query: Query): Single<ProductList> {
        return storesManager.getStoreOrError()
                .flatMap {
                    shopRepository.getProductsByCategory(it.id, query)
                }
    }
}
