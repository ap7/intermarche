package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi) : ProductSearchRepository {
    override fun searchProduct(query: Query): Single<ProductList> {
        return productSearchApi.search(query.storeId, query.toJson()).map(ProductsSearchResponseJson::toProductList)
    }
}
