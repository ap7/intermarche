package com.intermarche.moninter.data.scan

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository

class ScanInnitFeedbackRepositoryImp(private val preferencesStorage: LocalPreferences) :
    ScanInnitFeedbackRepository {

    override fun increaseScanNumber() {
        preferencesStorage.increaseInnitFeedbackScanNumber()
    }

    override fun getScanNumber(): Int {
        return preferencesStorage.getInnitFeedbackScanNumber()
    }
}
