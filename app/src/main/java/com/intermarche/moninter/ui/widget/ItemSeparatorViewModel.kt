package com.intermarche.moninter.ui.widget

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ItemSeparatorViewModel(
        override val layout: Int = R.layout.commons_item_separator,
        override val variable: Int = BR.viewModel,
        val colorRes: Int = R.color.grey_border) : AutobindedViewModel
