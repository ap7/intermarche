package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.support.constraint.Group
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint

class CumbersomeRecapView(override val view: View,
                          private val onDeleteCumbersome: () -> Unit) : ViewHolderDelegate<UiCumbersomeRecap> {
    private val cancelButtonView = view.findViewById<LoadingButton>(R.id.cumbersome_recap_delete_button)

    override fun bindItem(item: UiCumbersomeRecap) {
        cancelButtonView.setOnClickListener { onDeleteCumbersome() }
    }
}