package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class TutorialViewModel(val titleRes: Int,
                        val messageRes: Int,
                        private val onDismissListener: () -> Unit,
                        override val layout: Int = R.layout.tutorial_layout,
                        override val variable: Int = BR.model) : AutobindedViewModel {
    fun onDismiss() = onDismissListener()
}
