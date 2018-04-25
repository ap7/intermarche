package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.widget.LoadingButton

class CumbersomeRecapView(override val view: View,
                          private val onDeleteCumbersome: () -> Unit) : ViewHolderDelegate<UiCumbersomeRecap> {
    private val deleteButtonView = view.findViewById<LoadingButton>(R.id.cumbersome_recap_delete_button)

    override fun bindItem(item: UiCumbersomeRecap) {
        deleteButtonView.setOnClickListener { onDeleteCumbersome() }
    }
}