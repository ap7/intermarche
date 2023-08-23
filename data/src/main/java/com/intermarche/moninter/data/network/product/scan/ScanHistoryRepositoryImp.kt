package com.intermarche.moninter.data.network.product.scan

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.data.scan.ScanHistoryDao
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.product.scan.ScanHistoryRepository
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScanHistoryRepositoryImp(
    private val scanHistoryDao: ScanHistoryDao,
    val api: ProductSearchApi,
    val scoreLevelsRepository: ScoreLevelsRepository,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ScanHistoryRepository {

    override fun getScannedEan(): Single<List<String>> {
        return Single.just(scanHistoryDao.getLastEansScanned())
    }

    override suspend fun saveNewEans(ean: String) {
        withContext(backgroundDispatcher) {
            scanHistoryDao.saveEan(ean)
        }
    }

    override fun resetEans() {
        scanHistoryDao.resetEanScanned()
    }

    override fun deleteEan(ean: String) {
        scanHistoryDao.deleteEan(ean)
    }

    override fun getProductsDetails(
        storeId: String,
        eanList: List<String>,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                api.getProductsByEans(storeId, ProductsEansRequestJson(eanList))
                    .map {
                        it.products.map {
                            it.toProduct(scoreLevels)
                        }
                    }
            }
    }
}
