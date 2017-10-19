package com.intermarche.moninter.data

import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.data.remote.product.toProduct
import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.network.product.ProductApi
import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>
    data class Query(val pos: String, val text: String, val page: Int, val sortOrder: SortOrder)
    enum class SortOrder(val value: Int) {
        DEFAULT(0),
        PRICE_ASC(1),
        PRICE_DESC(2),
        CAP_ASC(3),
        CAP_DESC(4)
    }
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, 0, query.sortOrder.value)
                .map { response -> response.results.map { it.toProduct() } }
    }
}
