package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi) : ProductSearchRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productSearchApi.search(query.storeId,
                                       query.text,
                                       query.categoryId,
                                       query.pageIndex,
                                       query.pageSize,
                                       ProductSearchRequest(query.sortCriteria.toJson(),
                                                            query.sortOrder.toJson()))
                .map { response -> response.products.map { it.toProduct() } }
    }
}
