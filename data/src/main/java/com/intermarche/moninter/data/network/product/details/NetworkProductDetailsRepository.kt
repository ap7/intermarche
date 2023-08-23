package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.ItmInterceptor
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.CATEGORISATION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.FEATURES
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.INFORMATIONS
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRISCORE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRITION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.ORIGINE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.PRIX
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.toAdditiveDetailResponse
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.Tracking
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single

class NetworkProductDetailsRepository(
    private val productSearchApi: ProductSearchApi,
    private val itmInterceptor: ItmInterceptor,
    private val trackingContextCollector: PartnerTrackingContextCollector,
) : ProductDetailsRepository {

    override fun getProductDetails(
        storeId: String,
        productId: String,
        isMarketPlace: Boolean,
        scoreLevels: List<ScoreLevel>,
        considerStock: Boolean,
        tracking: Tracking?,
        itemId: String?,
        sponsorShipTag: String?,
    ): Single<Optional<ProductDetails>> {
        return if (considerStock) {
            productSearchApi.scan(
                productId,
                storeId,
                listOf(
                    CATEGORISATION.toString(),
                    INFORMATIONS.toString(),
                    NUTRISCORE.toString(),
                    NUTRITION.toString(),
                    PRIX.toString(),
                    ORIGINE.toString(),
                    FEATURES.toString(),
                ).joinToString(),
            )
        } else {
            itmInterceptor.trackingHeader = tracking
            trackingContextCollector.generateTrackingData(
                originType = OriginType.Product,
                sponsorShipTag = sponsorShipTag,
            )

            productSearchApi.productDetails(
                storeId,
                productId,
                listOf(
                    CATEGORISATION.toString(),
                    INFORMATIONS.toString(),
                    NUTRISCORE.toString(),
                    NUTRITION.toString(),
                    PRIX.toString(),
                    ORIGINE.toString(),
                    FEATURES.toString(),
                ),
                if (isMarketPlace) CatalogType.MKP.name else null,
                itemId,
            )
        }
            .map {
                trackingContextCollector.recycle()
                Optional(it.toDomain(scoreLevels))
            }
    }

    override fun getAdditiveDetails(ids: String): Single<List<AdditiveDetail>> {
        return productSearchApi
            .additiveDetails(ids)
            .map {
                it.toAdditiveDetailResponse() ?: arrayListOf()
            }
    }

    enum class ProductDetailsApiExtensions {
        CATEGORISATION,
        INFORMATIONS,
        NUTRISCORE,
        NUTRITION,
        PRIX,
        ORIGINE,
        FEATURES,
    }
}
