package com.intermarche.moninter.domain.product.scan

import io.reactivex.Single

interface ScanHistoryRepository {
    fun getScannedEan(): Single<List<String>>
    fun saveNewEans(ean: String)
    fun resetEans()
    fun deleteEan(ean: String)
}
