package com.intermarche.moninter.ui.product.additives

import android.content.Context
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.AdditiveDetailSource
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductAdditiveSourcesViewHolder(val additiveSource: AdditiveDetailSource,
                                       override val layout: Int = R.layout.product_additive_explanation_sources,
                                       override val variable: Int = BR.model) : AutobindedViewModel {

    fun hasTitle() = additiveSource.title.isNotBlank()
    fun hasPublisher() = additiveSource.publisher.isNotBlank()
    fun hasAuthor() = additiveSource.author.isNotBlank()
    fun hasYear() = additiveSource.year.isNotBlank()

}
