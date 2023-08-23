package com.intermarche.moninter.ui.checkout.orderrecap

import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class OrderRecapContactNumberViewHolder(
    val phoneNumber: String,
    override val layout: Int = R.layout.order_recap_contact_number_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel
