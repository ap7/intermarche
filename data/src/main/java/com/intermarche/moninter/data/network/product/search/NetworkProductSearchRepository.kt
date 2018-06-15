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

    override fun usualProducts(accountId: String): Single<List<Product>> {
        return productSearchApi.usualProducts(accountId)
                .map { it.map { it.toProduct() } }
    }

    override fun autocomplete(storeId: String, keyword: String): Single<List<String>> {
        return productSearchApi.autocomplete(storeId, keyword).map { it.suggestions }
    }
}
