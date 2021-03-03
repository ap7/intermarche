package com.intermarche.moninter.ui.shared.viewmodel

import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class LoaderAutobindedViewModel(): AutobindedViewModel {
    override val layout = R.layout.commons_loader
    override val variable = BR.model
}
