package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi) : ProductSearchRepository {
    override fun searchProduct(query: Query): Single<ProductList> {
        return productSearchApi.search(
                query.storeId,
                ProductSearchRequestJson(keyword = query.text,
                                         filters = query.filters.map { it.toJson() },
                                         sortCriteria = query.sortCriteria.toJson(),
                                         sortOrder = query.sortOrder.toJson(),
                                         page = query.pageIndex,
                                         pageSize = query.pageSize,
                                         category = query.categoryId
                )
        ).map { response ->
            ProductList(response.metadata.totalProductCount,
                        response.metadata.currentPage,
                        response.metadata.totalPages,
                        response.products.map { it.toProduct() },
                        response.filters.map { it.toFilter() })
        }
    }
}
