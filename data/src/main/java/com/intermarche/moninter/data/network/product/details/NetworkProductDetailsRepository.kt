package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.CATEGORISATION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.INFORMATIONS
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.MARKETPLACE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRISCORE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRITION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.ORIGINE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.PRIX
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

class NetworkProductDetailsRepository(private val productSearchApi: ProductSearchApi) : ProductDetailsRepository {

    override fun getProductDetails(storeId: String, productId: String): Single<Optional<ProductDetails>> {
        return productSearchApi.productDetails(storeId, productId, listOf(CATEGORISATION.toString(),
                                                                          INFORMATIONS.toString(),
                                                                          MARKETPLACE.toString(),
                                                                          NUTRISCORE.toString(),
                                                                          NUTRITION.toString(),
                                                                          PRIX.toString(),
                                                                          ORIGINE.toString())).map { Optional(it.toDomain()) }
    }

    enum class ProductDetailsApiExtensions {
        CATEGORISATION,
        INFORMATIONS,
        MARKETPLACE,
        NUTRISCORE,
        NUTRITION,
        PRIX,
        ORIGINE
    }
}