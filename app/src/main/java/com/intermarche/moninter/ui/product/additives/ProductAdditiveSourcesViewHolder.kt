package com.intermarche.moninter.ui.product.additives

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableFloat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.AdditiveDetailSource
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductAdditiveSourcesViewHolder(val additiveSource: AdditiveDetailSource,
                                       override val layout: Int = R.layout.product_additive_explanation_sources,
                                       override val variable: Int = BR.model) : AutobindedViewModel
