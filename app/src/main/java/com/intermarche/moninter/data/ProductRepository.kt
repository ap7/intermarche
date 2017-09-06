package com.intermarche.moninter.data

import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.product.ProductApi
import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>
    data class Query(val pos: String, val text: String, val page: Int, val size: Int, val sortOrder: Int)
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, query.size)
                .map { response -> response.results.map { it.toProduct() } }
    }

}