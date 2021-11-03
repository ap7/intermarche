package com.intermarche.moninter.data.scan

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.scan.ScanInnitFeedbackRepository

class ScanInnitFeedbackRepositoryImp(private val preferencesStorage: LocalPreferences) : ScanInnitFeedbackRepository {

    override fun storeLatestDisplayDate(date: Long) {
        preferencesStorage.storeInnitFeedbackLatestDisplayDate(date)
    }

    override fun getLatestDisplayDate(): Long {
        return preferencesStorage.getInnitFeedbackLatestDisplayDate()
    }

    override fun increaseScanNumber() {
        preferencesStorage.increaseInnitFeedbackScanNumber()
    }

    override fun getScanNumber(): Int {
        return preferencesStorage.getInnitFeedbackScanNumber()
    }

    override fun clearScanNumber() {
        preferencesStorage.clearInnitFeedbackScanNumber()
    }
}
