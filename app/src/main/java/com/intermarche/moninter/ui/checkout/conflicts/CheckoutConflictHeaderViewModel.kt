package com.intermarche.moninter.ui.checkout.conflicts

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class CheckoutConflictHeaderViewModel(
        private val name: Int,
        override val layout: Int = R.layout.checkout_conflict_header_item,
        override val variable: Int = BR.model) : AutobindedViewModel {

    val nameValue: Int
        get() = name


}
