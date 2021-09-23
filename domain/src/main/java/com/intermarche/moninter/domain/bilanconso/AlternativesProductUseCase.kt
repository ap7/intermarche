package com.intermarche.moninter.domain.bilanconso

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.product.details.handleEan8IfNeeded
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import timber.log.Timber

class AlternativesProductUseCase(
        val productRepository: ProductDetailsRepository,
        val scoreLevelsRepository: ScoreLevelsRepository,
        val storesManager: UserStoresManager,
        val userProfile: UserProfile) {

    fun getAlternatives(source: AlternativesProductSource?, idProduct: String): Single<List<Product>>? {
        return when (source) {
            AlternativesProductSource.INNIT -> {
                getAlternativesFromInnit(idProduct)
            }
            else -> {
                null
            }
        }
    }

    private fun getAlternativesFromInnit(ean: String): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
                .onErrorReturn {
                    Timber.e(it)
                    emptyList()
                }.flatMap { scoreLevels ->
                    storesManager.getStoreOrError()
                            .flatMap { store ->
                                productRepository.getProductDetails(
                                        storeId = store.id,
                                        considerStock = true,
                                        productId = handleEan8IfNeeded(ean),
                                        scoreLevels = scoreLevels
                                ).flatMap { productDetails ->
                                    val listProducts = if (productDetails.isPresent) productDetails.get().alternativesProducts else arrayListOf()
                                    Single.just(listProducts)
                                }
                            }
                }
    }
}

enum class AlternativesProductSource(val scope: RecommendationScope = RecommendationScope.PRODUCT) {
    INNIT
}
