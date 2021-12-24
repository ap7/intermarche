package com.intermarche.moninter.ui.shared.viewmodel

import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class LoaderAutobindedViewModel(
    val backgroundRes: Int = R.color.white_eighty
) : AutobindedViewModel {
    override val layout = R.layout.commons_loader
    override val variable = BR.model
}
