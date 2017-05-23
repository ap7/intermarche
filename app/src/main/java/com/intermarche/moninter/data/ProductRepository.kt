package com.intermarche.moninter.data

import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.product.Product
import com.intermarche.moninter.network.product.ProductApi
import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>

    data class Query(val pos: Int, val text: String)
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text).map { response -> response.results }
    }
}
