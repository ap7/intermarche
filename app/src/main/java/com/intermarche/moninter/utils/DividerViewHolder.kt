package com.intermarche.moninter.utils

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

data class DividerViewHolder(
        val colorBackground: Int = R.color.suggestions_divider,
        override val layout: Int = R.layout.divider_layout,
        override val variable: Int = BR.model) : AutobindedViewModel

