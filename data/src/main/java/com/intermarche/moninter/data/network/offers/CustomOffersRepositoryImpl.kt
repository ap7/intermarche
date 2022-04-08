package com.intermarche.moninter.data.network.offers

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.offers.CustomOfferResponse
import com.intermarche.moninter.domain.offers.CustomOffersRepository
import com.intermarche.moninter.domain.product.Product
import java.lang.NullPointerException
import timber.log.Timber

class CustomOffersRepositoryImpl(private val api: CustomOffersApi) :
    CustomOffersRepository {

    @SuppressWarnings("TooGenericExceptionCaught")
    override suspend fun getCustomOffers(
        userId: String,
        cardId: String
    ): Result<CustomOfferResponse> =
        executeSafeApiResponse {
            api.getCustomOffers(
                userId = userId,
                cardId = cardId
            )
        }.map {
            try {
                it.toDomain()
            } catch (exception: NullPointerException) {
                Timber.e(exception)
                CustomOfferResponse(0, emptyList())
            }
        }

    override suspend fun getCustomOfferProducts(
        offerId: String,
        storeId: String
    ): Result<List<Product>> =
        executeSafeApiResponse {
            api.getCustomOfferProducts(
                offerId,
                storeId
            )
        }.map { response ->
            response.products.map { product ->
                product.toProduct()
            }
        }

    override suspend fun favOffer(userId: String, body: CustomOffer): Result<Boolean> =
        executeSafeApiResponse {
            api.favOffer(
                userId,
                body.toData()
            )
        }.map {
            it.updated
        }

    override suspend fun unfavOffer(userId: String, offerId: String): Result<Boolean> =
        executeSafeApiResponse {
            api.unfavOffer(
                userId,
                offerId
            )
        }.map {
            it.updated
        }
}
