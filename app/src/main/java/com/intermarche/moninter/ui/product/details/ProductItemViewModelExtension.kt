package com.intermarche.moninter.ui.product.details

import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel

@Deprecated("used for backward compatibility, delete when newDesignFF is deleted")
fun ProductItemViewModel.isOriginValid(): Boolean {
    cellModel.product.productOrigin?.let {
        return it.isNotBlank() && !it.equals("-", false)
    }
    return false
}
