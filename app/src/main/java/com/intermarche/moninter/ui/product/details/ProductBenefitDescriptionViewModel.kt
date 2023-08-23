package com.intermarche.moninter.ui.product.details

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductBenefitDescriptionViewModel(
    val description: String,
    override val layout: Int = R.layout.benefit_description_text_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel
