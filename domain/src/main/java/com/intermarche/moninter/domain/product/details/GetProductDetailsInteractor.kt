package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import timber.log.Timber

class GetProductDetailsInteractor(private val productDetailsRepository: ProductDetailsRepository,
                                  private val storesManager: UserStoresManager,
                                  private val scoreLevelsRepository: ScoreLevelsRepository) {

    fun get(product: Product): Single<ProductDetails> {
        return storesManager.getStoreOrError()
                .flatMap { store ->
                    productDetailsRepository.getProductDetails(
                            storeId = store.id,
                            productId = product.idProduit,
                            isMarketPlace = product.marketPlace != null
                    )
                }.map {
                    it.get()
                }
                .flatMap { productDetails ->
                    return@flatMap productDetails.getScoreInnit()?.let {
                        Single.zip<Optional<ScoreLevel>, ProductDetails, ProductDetails>(scoreLevelsRepository.getScoreLevelByKey(it.keyRating), Single.just(productDetails), BiFunction { scoreLevel, productDetailsLocal ->
                            productDetailsLocal.getScoreInnit()?.scoreLevel = scoreLevel.value
                            return@BiFunction productDetailsLocal
                        }).onErrorReturn { t ->
                            Timber.e(t.toString())
                            productDetails
                        }
                    } ?: kotlin.run {
                        Single.just(productDetails)
                    }
                }


    }


    fun getProductById(productId: String): Single<Optional<ProductDetails>> {
        return storesManager.getStoreOrError()
                .flatMap {
                    productDetailsRepository.getProductDetails(
                            storeId = it.id,
                            productId = productId
                    )
                }.flatMap { productDetails ->
                    return@flatMap productDetails.get().getScoreInnit()?.let {
                        Single.zip<Optional<ScoreLevel>, Optional<ProductDetails>, Optional<ProductDetails>>(scoreLevelsRepository.getScoreLevelByKey(it.keyRating), Single.just(productDetails), BiFunction { scoreLevel, productDetailsLocal ->
                            productDetailsLocal.get().getScoreInnit()?.scoreLevel = scoreLevel.value
                            return@BiFunction productDetailsLocal
                        }).onErrorReturn { t ->
                            Timber.e(t.toString())
                            productDetails
                        }
                    } ?: kotlin.run {
                        Single.just(productDetails)
                    }
                }
    }

    fun getStoreId(): Single<String> {
        return storesManager.getStoreOrError()
                .map {
                    it.id
                }
    }

    fun getAdditiveDetails(ids: String): Single<List<AdditiveDetail>> {
        return productDetailsRepository.getAdditiveDetails(ids)
    }

}
