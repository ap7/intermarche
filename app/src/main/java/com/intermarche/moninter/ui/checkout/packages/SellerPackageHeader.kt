package com.intermarche.moninter.ui.checkout.packages

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

data class SellerPackageHeader(
    val index: Int,
    override val layout: Int = R.layout.seller_package_header,
    override val variable: Int = BR.model,
) : AutobindedViewModel
