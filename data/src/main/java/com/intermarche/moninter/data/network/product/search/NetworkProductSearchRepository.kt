package com.intermarche.moninter.data.network.product.search

import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import io.reactivex.Single


class NetworkProductSearchRepository(private val productSearchApi: ProductSearchApi) : ProductSearchRepository {
    override fun searchProduct(storeId: String, query: Query): Single<ProductList> {
        return productSearchApi.search(storeId, query.toJson()).map(ProductsSearchResponseJson::toProductList)
    }

    override fun usualProducts(accountId: String, storeId: String): Single<List<Product>> {
        return productSearchApi.usualProducts(accountId, storeId)
                .map { it.map { it.toProduct() } }
    }
}
