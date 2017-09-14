package com.intermarche.moninter.data

import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.product.ProductApi
import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(query: Query): Single<List<Product>>
    data class Query(val pos: String, val text: String, val page: Int, val sortOrder: SortOrder)
    enum class SortOrder {
        DEFAULT,
        PRICE_ASC,
        PRICE_DESC,
        CAP_ASC,
        CAP_DESC
    }

    fun getSortOrderValue(order: SortOrder): Int {
        return when (order) {
            ProductRepository.SortOrder.DEFAULT -> 0
            ProductRepository.SortOrder.PRICE_ASC -> 1
            ProductRepository.SortOrder.PRICE_DESC -> 2
            ProductRepository.SortOrder.CAP_ASC -> 3
            ProductRepository.SortOrder.CAP_DESC -> 4
        }
    }
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(query: Query): Single<List<Product>> {
        return productApi.search(query.pos, query.text, query.page, 20, getSortOrderValue(query.sortOrder))
                .map { response -> response.results.map { it.toProduct() } }
    }

}