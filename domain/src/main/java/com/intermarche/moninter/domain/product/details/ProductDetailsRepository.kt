package com.intermarche.moninter.domain.product.details

import io.reactivex.Single

interface ProductDetailsRepository {

    fun getProductDetails(storeId: String, productId: String): Single<ProductDetails>

}