package com.intermarche.moninter.ui.checkout.conflicts

import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class CheckoutConflictHeaderViewModel(
        private val name: String,
        private val shouldShowDeleteBtn: Boolean,
        override val layout: Int = R.layout.checkout_conflict_header_item,
        val callback: () -> Unit,
        override val variable: Int = BR.model) : AutobindedViewModel {

    val nameValue: String
        get() = name

    val showDeleteAll: Boolean
        get() = shouldShowDeleteBtn

    fun deleteAll(view: View) {
        callback.invoke()
    }

}
