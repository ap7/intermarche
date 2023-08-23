package com.intermarche.moninter.ui.checkout.packages

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class SellerRecapDeliveryItemViewHolder(
    val sellerName: String,
    override val layout: Int = R.layout.cart_recap_seller_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel
