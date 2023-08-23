package com.intermarche.moninter.ui.checkout.packages

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class SellerPackageProductItem(
    val label: CharSequence,
    val image: String?,
    val quantity: Int,
    override val layout: Int = R.layout.seller_package_product_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel
