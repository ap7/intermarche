package com.intermarche.moninter.domain.product.details

import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import timber.log.Timber

class GetProductDetailsInteractor(private val productDetailsRepository: ProductDetailsRepository,
                                  private val storesManager: UserStoresManager,
                                  private val scoreLevelsRepository: ScoreLevelsRepository) {

    fun get(product: Product): Single<ProductDetails> {
        return getProductById(productId = product.idProduit, isMarketPlace = product.marketPlace != null)
                .map {
                    it.get()
                }
    }


    fun getProductById(productId: String, isMarketPlace: Boolean = false,fromScan:Boolean=false): Single<Optional<ProductDetails>> {
        return scoreLevelsRepository.getScoreLevels()
                .onErrorReturn {
                    Timber.e(it)
                    emptyList()
                }.flatMap { scoreLevels ->
                    storesManager.getStoreOrError()
                            .flatMap {
                                productDetailsRepository.getProductDetails(
                                        storeId =it.id,
                                        productId = handleEan8IfNeeded(productId),
                                        isMarketPlace = isMarketPlace,
                                        scoreLevels = scoreLevels,
                                        considerStock = if (FeatureFlippingConfig.isScanExtendedEnabled()||FeatureFlippingConfig.isScanExtendedV2Enabled()) fromScan else false
                                )
                            }
                }
    }

    private fun handleEan8IfNeeded(ean: String): String {
        if (ean.length == 8) {
            // If the ean of the scanned product is on 8 digits,
            // we need to manually add 5 zeros at the start of the ean to transform it to an EAN13
            // This way the endpoint will recognise it
            return "00000$ean"
        }
        return ean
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
