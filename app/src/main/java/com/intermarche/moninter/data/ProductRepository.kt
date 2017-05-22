package com.intermarche.moninter.data

import com.intermarche.moninter.network.product.Product
import com.intermarche.moninter.network.product.ProductApi
import io.reactivex.Single

interface ProductRepository {
    fun searchProduct(pdv: Int, query: String): Single<List<Product>>
}

class NetworkProductRepository(private val productApi: ProductApi) : ProductRepository {
    override fun searchProduct(pdv: Int, query: String): Single<List<Product>> {
        return productApi.search(pdv, query).map { response -> response.results }
    }
}
