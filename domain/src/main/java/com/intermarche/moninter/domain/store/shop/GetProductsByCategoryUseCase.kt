package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single


class GetProductsByCategoryUseCase(private val shopRepository: ShopRepository,
                                   private val storesManager: UserStoresManager) {

    fun execute(shop: Shop, query: Query): Single<ProductList> {

        // if "Promotions" and page 1 use the list from the previous WS
        //return
//        if (query.shopCategory?.categoryId == DEFAULT_CATEGORY_ID && query.pageIndex == 1) Single.just(shop.defaultCategoryProducts.toProductList())
//        else
        return storesManager.getStoreOrError()
                .flatMap {
                    shopRepository.getProductsByCategory(it.id, query)
                }
    }
}

private const val DEFAULT_CATEGORY_ID = "-1"
