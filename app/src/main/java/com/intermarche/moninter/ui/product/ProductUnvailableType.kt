package com.intermarche.moninter.ui.product

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType.PRODUCT_STOCK_ZERO

enum class ProductInfoUnavailableType(
    val specialLabel: Int,
    val alpha: Float = 1.0F,
    val picto: Int?,
) {
    PRODUCT_NOT_SOLD_IN_PDV(
        specialLabel = R.string.product_not_availble,
        alpha = 0.5F,
        picto = R.drawable.ic_unavailble_catalogue,
    ),
    PRODUCT_STOCK_ZERO(
        specialLabel = R.string.product_not_availble,
        picto = R.drawable.ic_unavailable_zero_stock,
    ),
}

val Product.productInfoUnavailableType: ProductInfoUnavailableType?
    get() {
        return if (this.isAvailable || this.addToCartRules != null) {
            null
        } else {
            val isInPdvCatalog = isAvailableInStore ?: false
            if (isInPdvCatalog) {
                if (stock > 0) PRODUCT_NOT_SOLD_IN_PDV else PRODUCT_STOCK_ZERO
            } else {
                PRODUCT_NOT_SOLD_IN_PDV
            }
        }
    }
