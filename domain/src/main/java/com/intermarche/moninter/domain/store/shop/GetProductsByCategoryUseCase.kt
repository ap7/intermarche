package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.DEFAULT_PAGE_SIZE
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single


class GetProductsByCategoryUseCase(private val shopRepository: ShopRepository,
                                   private val storesManager: UserStoresManager) {

    fun execute(shop: Shop, lastTotalCountProduct: Int, query: Query): Single<ProductList> {

        // if "Promotions" and page 1 use the list from the previous WS
        return if (query.shopCategory?.categoryId == DEFAULT_CATEGORY_ID && query.pageIndex == 1) Single.just(shop.defaultCategoryProducts.toProductList())
        else storesManager.getStoreOrError()
                .flatMap {
                    shopRepository.getProductsByCategory(it.id, lastTotalCountProduct, query)
                }
    }
}

private const val DEFAULT_CATEGORY_ID = "-1"
//Size+1 to mock the pagination due to WS not returning real totalCount
private fun List<Product>.toProductList() = ProductList(totalCount = if (size >= DEFAULT_PAGE_SIZE) size + 1 else size, lastPageIndex = 1, totalPageCount = 1, products = this, filters = emptyList())
