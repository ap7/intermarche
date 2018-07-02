package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

class GetProductDetailsInteractor(private val productDetailsRepository: ProductDetailsRepository,
                                  private val userProfile: UserProfile) {

    fun get(product: Product): Single<ProductDetails> {
        val storeId = userProfile.getDriveStore()?.id
        val externalId = product.ean13

        return if (storeId == null) Single.error(IllegalStateException("A store should be set at that point."))
        else productDetailsRepository.getProductDetails(
                storeId = storeId,
                productId = externalId
        )
    }

}
