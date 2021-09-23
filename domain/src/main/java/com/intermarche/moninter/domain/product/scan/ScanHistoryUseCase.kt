package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.product.details.handleEan8IfNeeded
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.utils.Optional
import io.reactivex.Single
import timber.log.Timber

class ScanHistoryUseCase(val scanRepository: ScanHistoryRepository,
                         val productRepository: ProductDetailsRepository,
                         val scoreLevelsRepository: ScoreLevelsRepository,
                         val storesManager: UserStoresManager,
                         val userProfile: UserProfile) {

    fun getScannedProducts(): Single<List<ProductDetails?>>? {
        // We fetch score levels
        return scoreLevelsRepository.getScoreLevels()
                .onErrorReturn {
                    Timber.e(it)
                    emptyList()
                }.flatMap { scoreLevels ->
                    // We get the current store
                    storesManager.getStoreOrError()
                            .flatMap { store ->
                                // We use score level and store to create the products from the EANs
                                scanRepository.getScannedEan().flatMap { listEans ->
                                    Single.zip(
                                            // Map of Single<ProductDetails> request
                                            listEans.reversed().map { ean ->
                                                productRepository.getProductDetails(
                                                        storeId = store.id,
                                                        considerStock = true,
                                                        productId = handleEan8IfNeeded(ean),
                                                        scoreLevels = scoreLevels
                                                )
                                            }) { listProducts ->
                                        // We filter out all the Optionnal not present
                                        listProducts.filter { optionnalProduct ->
                                            val productDetails = optionnalProduct as Optional<*>?
                                            productDetails?.isPresent ?: false
                                        }.map { product ->
                                            // We return a list of ProductDetails
                                            val productDetails = product as Optional<*>?
                                            productDetails?.get() as ProductDetails
                                        }
                                    }
                                }
                            }
                }
    }

    fun storeEan(ean: String) {
        scanRepository.saveNewEans(ean)
    }


    fun resetEans() {
        scanRepository.resetEans()
    }

    fun deleteEan(ean: String) {
        scanRepository.deleteEan(ean)
    }


}
