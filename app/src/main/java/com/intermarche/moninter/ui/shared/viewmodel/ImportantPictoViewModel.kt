package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

interface ImportantPictoViewModel {
    val label: String?
    val imageUrl: String
    val points: String?
    val background: Int?
    val contentDescription: String
}

class FiftyYearsViewModel(fiftyYears: Pictogram) : ImportantPictoViewModel {
    override val label: String? = null
    override val imageUrl: String = fiftyYears.imageUrl
    override val points: String? = null
    override val background: Int? = null
    override val contentDescription: String = fiftyYears.labelCategory

}


class CollectorViewModel(val collector: Collector,
                         override val layout: Int = R.layout.product_important_picto_view,
                         override val variable: Int = BR.model) : ImportantPictoViewModel, AutobindedViewModel {
    override val label = collector.collectorLabel
    override val imageUrl = collector.collectorIcon
    override val points = "+${collector.collectorPoint}"
    override val background: Int? = R.drawable.product_collector_shape
    override val contentDescription: String = "$points $label"
}