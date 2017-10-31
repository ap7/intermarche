package com.intermarche.moninter.data

import com.intermarche.moninter.data.remote.product.ProductApi
import com.intermarche.moninter.data.remote.product.toProduct
import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.domain.ProductRepository
import com.intermarche.moninter.domain.ProductRepository.Query
import io.reactivex.Single


class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, 0, query.sortOrder.value)
                .map { response -> response.results.map { it.toProduct() } }
    }
}
