package com.intermarche.moninter.ui.home.view

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.isFrFlavor
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class HomeAlcoholLawViewModel(
    override val layout: Int = R.layout.alcohol_law_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel {
    val isFrFlavor = isFrFlavor()
}
