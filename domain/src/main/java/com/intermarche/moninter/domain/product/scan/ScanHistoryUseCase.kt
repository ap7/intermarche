package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.details.ProductDetailsRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class ScanHistoryUseCase(
    val scanRepository: ScanHistoryRepository,
    val productRepository: ProductDetailsRepository,
    val scoreLevelsRepository: ScoreLevelsRepository,
    val storesManager: UserStoresManager,
    val userProfile: UserProfile,
) {

    fun getScannedProductsDetails(): Single<List<Product>> {
        return storesManager.getStoreOrError()
            .flatMap { store ->
                scanRepository.getScannedEan().flatMap { listEans ->
                    if (listEans.isEmpty()) {
                        Single.just(emptyList())
                    } else {
                        scanRepository.getProductsDetails(store.id, listEans)
                    }
                }
            }
    }

    suspend fun storeEan(ean: String) {
        scanRepository.saveNewEans(ean)
    }

    fun resetEans() {
        scanRepository.resetEans()
    }

    fun deleteEan(ean: String) {
        scanRepository.deleteEan(ean)
    }
}
