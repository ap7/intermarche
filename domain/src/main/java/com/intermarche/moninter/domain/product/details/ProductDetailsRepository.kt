package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

interface ProductDetailsRepository {

    fun getProductDetails(storeId: String, productId: String): Single<Optional<ProductDetails>>

}