package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ProductHeaderViewModel(val title: String,
                             override val layout: Int = R.layout.universe_list_header,
                             override val variable: Int = BR.model) : AutobindedViewModel