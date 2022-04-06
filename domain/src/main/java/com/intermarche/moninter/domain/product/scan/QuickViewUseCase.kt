package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.product.details.ProductDetails

const val ScanInnitNumberThreshold = 2

class QuickViewUseCase(private val repo: ScanInnitFeedbackRepository) {

    suspend fun canAskForFeedback(productDetails: ProductDetails): Boolean {
        return if (productDetails.getScoreInnit() != null) {
            repo.increaseScanNumber()
            isNumberValid()
        } else {
            false
        }
    }

    private suspend fun isNumberValid(): Boolean {
        return repo.getScanNumber() >= ScanInnitNumberThreshold
    }
}
