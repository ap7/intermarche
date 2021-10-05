package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.product.details.ProductDetails
import io.reactivex.Single

interface ScanHistoryRepository {
    fun getScannedEan(): Single<List<String>>
    fun saveNewEans(ean: String)
    fun resetEans()
    fun deleteEan(ean: String)
    fun getProductsDetails(storeId: String, eanList: List<String>): Single<List<ProductDetails>>
}
