package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

class NetworkProductDetailsRepository(private val productSearchApi: ProductSearchApi) : ProductDetailsRepository {

    override fun getProductDetails(storeId: String, productId: String): Single<Optional<ProductDetails>> {
        return productSearchApi.productDetails(storeId, productId).map { Optional(it.toDomain()) }
    }
}