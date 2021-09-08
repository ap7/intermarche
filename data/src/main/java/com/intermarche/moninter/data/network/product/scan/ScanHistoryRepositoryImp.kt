package com.intermarche.moninter.data.network.product.scan

import com.intermarche.moninter.data.scan.ScanHistoryDao
import com.intermarche.moninter.domain.product.scan.ScanHistoryRepository
import io.reactivex.Single

class ScanHistoryRepositoryImp(private val scanHistoryDao: ScanHistoryDao) : ScanHistoryRepository {

    override fun getScannedEan(): Single<List<String>> {
        return Single.just(scanHistoryDao.getLastEansScanned())
    }

    override fun saveNewEans(ean: String) {
        scanHistoryDao.saveEan(ean)
    }

    override fun resetEans() {
       scanHistoryDao.resetEanScanned()
    }

    override fun deleteEan(ean: String) {
       scanHistoryDao.deleteEan(ean)
    }


}
