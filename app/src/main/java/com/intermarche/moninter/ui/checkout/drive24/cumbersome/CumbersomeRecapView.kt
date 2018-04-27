package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.view.View
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate

class CumbersomeRecapView(override val view: View,
                          private val onDeleteCumbersome: () -> Unit) : ViewHolderDelegate<UiCumbersomeRecap> {
    private val deleteButtonView = view.findViewById<Button>(R.id.cumbersome_recap_delete_button)

    override fun bindItem(item: UiCumbersomeRecap) {
        deleteButtonView.setOnClickListener { onDeleteCumbersome() }
    }
}