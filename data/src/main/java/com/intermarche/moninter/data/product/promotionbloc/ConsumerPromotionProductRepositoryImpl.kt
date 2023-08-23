package com.intermarche.moninter.data.product.promotionbloc

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProduct
import com.intermarche.moninter.domain.home.promotionbloc.ConsumerPromotionProductRepository
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import kotlinx.coroutines.rx2.await

class ConsumerPromotionProductRepositoryImpl(
    private val api: ConsumerPromotionProductApi,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) : ConsumerPromotionProductRepository {
    override suspend fun getConsumerPromotionProduct(customerId: String): Result<ConsumerPromotionProduct> {
        return executeSafeApiCall {
            val listScoreLevel = scoreLevelsRepository.getScoreLevels().await()
            val consumerPromotionProductList = api.fetchConsumerPromotionProduct(customerId)
            val productList = consumerPromotionProductList.map { consumerPromotionProductResponse ->
                consumerPromotionProductResponse.toProduct(
                    scoreLevel = listScoreLevel,
                )
            }
            ConsumerPromotionProduct(productList)
        }
    }
}
