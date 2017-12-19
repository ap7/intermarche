package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.search.FilterGroup
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi) : ProductSearchRepository {
    override fun searchProduct(query: Query): Single<ProductList> {
        return productSearchApi.search(query.storeId,
                                       query.text,
                                       query.categoryId,
                                       query.pageIndex,
                                       query.pageSize,
                                       ProductSearchRequest(query.sortCriteria.toJson(),
                                                            query.sortOrder.toJson(),
                                                            query.filters.map { it.toJson() }))
                .map { response ->
                    ProductList(response.metadata.totalProductCount,
                                response.metadata.currentPage,
                                response.metadata.totalPages,
                                response.products.map { it.toProduct() },
                                response.filters.map { it.toFilter() }.groupBy { it.type }.map { (type, filters) -> FilterGroup(type, filters) })
                }
    }
}
