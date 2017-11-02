package com.intermarche.moninter.data.network

import com.intermarche.moninter.data.network.product.ProductApi
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductRepository
import com.intermarche.moninter.domain.product.ProductRepository.Query
import io.reactivex.Single


class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, 0, query.sortOrder.value)
                .map { response -> response.results.map { it.toProduct() } }
    }
}
