package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel


class CollectorViewModel(val collector: Collector?,
                         override val layout: Int = R.layout.product_collector_view,
                         override val variable: Int = BR.model) : AutobindedViewModel {
    val isCollector = collector != null
    val label = collector?.collectorLabel
    val imageUrl = collector?.collectorIcon
    val pointNumber: Array<Int> = arrayOf(collector?.collectorPoint ?: 0)
    val resIdPointNumber = R.string.search_product_collector_count
}