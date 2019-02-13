package com.intermarche.moninter.ui.checkout.conflicts

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class CheckoutConflictInfoItemViewModel(
        private val textId: Int,
        override val layout: Int = R.layout.checkout_conflict_information_item,
        override val variable: Int = BR.model) : AutobindedViewModel {

    val text: Int
        get() = textId

}
