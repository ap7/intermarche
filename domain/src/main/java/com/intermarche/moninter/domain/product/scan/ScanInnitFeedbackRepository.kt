package com.intermarche.moninter.domain.product.scan

interface ScanInnitFeedbackRepository {
    fun storeLatestDisplayDate(date: Long)
    fun getLatestDisplayDate(): Long
    fun increaseScanNumber()
    fun getScanNumber(): Int
    fun clearScanNumber()
}
