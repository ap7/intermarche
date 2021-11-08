package com.intermarche.moninter.domain.product.scan

import com.intermarche.moninter.domain.product.details.ProductDetails

class QuickViewUseCase {

    fun canAskForFeedback(productDetails: ProductDetails): Boolean {
        return productDetails.getScoreInnit() != null
    }
}
