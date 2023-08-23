package com.intermarche.moninter.ui.checkout.orderrecap

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class OrderRecapDeliveryCommentViewHolder(
    val message: String,
    override val layout: Int = R.layout.order_recap_delivery_comment_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel
