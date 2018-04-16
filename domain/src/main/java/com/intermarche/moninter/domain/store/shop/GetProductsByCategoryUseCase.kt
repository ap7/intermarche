package com.intermarche.moninter.domain.store.shop

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class GetProductsByCategoryUseCase(private val shopRepository: ShopRepository,
                                   val localPreferences: LocalPreferences) {

    fun execute(shop: Shop, query: Query): Single<ProductList> {
        return if (query.shopCategory!!.categoryId == DEFAULT_CATEGORY_ID) Single.just(shop.defaultCategoryProducts.toProductList())
        else shopRepository.getProductsByCategory(localPreferences.getDriveStore()!!.id, query)
    }
}

private const val DEFAULT_CATEGORY_ID = "-1"
private fun List<Product>.toProductList() = ProductList(size, 1, 1, this, emptyList())
