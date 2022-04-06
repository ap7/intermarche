package com.intermarche.moninter.domain.product.scan

interface ScanInnitFeedbackRepository {
    fun increaseScanNumber()
    fun getScanNumber(): Int
}
