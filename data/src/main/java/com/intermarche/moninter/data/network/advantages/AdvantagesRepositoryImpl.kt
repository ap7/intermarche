package com.intermarche.moninter.data.network.advantages

import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.advantages.AdvantagesRepository
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.CustomOfferResponse
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.tools.log.ExceptionReporter

class AdvantagesRepositoryImpl(
    private val api: AdvantagesAPI,
    val exceptionReporter: ExceptionReporter,
) : AdvantagesRepository {

    override suspend fun getCustomOffers(
        userId: String,
        cardId: String,
        page: Long,
        favorite: Boolean,
    ): Result<CustomOfferResponse> =
        executeSafeApiResponse {
            api.getCustomOffers(
                userId = userId,
                cardId = cardId,
                body = CustomOfferRequestJson(page, favorite),
            )
        }.mapCatching {
            it.toDomain()
        }

    override suspend fun getCustomOfferProducts(
        userId: String,
        offerId: String,
        storeId: String,
        scoreLevels: List<ScoreLevel>,
    ): Result<List<Product>> =
        executeSafeApiResponse {
            api.getCustomOfferProducts(
                userId,
                offerId,
                storeId,
            )
        }.mapCatching { response ->
            response.products.map { product ->
                product.toProduct(scoreLevels)
            }
        }

    override suspend fun favOffer(userId: String, body: CustomOffer): Result<Unit> =
        executeNoBodyApiResponse {
            api.favOffer(
                userId,
                body.toData(),
            )
        }

    override suspend fun unfavOffer(userId: String, offerId: String): Result<Unit> =
        executeNoBodyApiResponse {
            api.unfavOffer(
                userId,
                offerId,
            )
        }

    override suspend fun getBenefits(userId: String): Result<BenefitsAdvantages> =
        executeSafeApiResponse { api.getBenefits(userId) }.mapCatching { response ->
            response.toDomain()
        }
}
