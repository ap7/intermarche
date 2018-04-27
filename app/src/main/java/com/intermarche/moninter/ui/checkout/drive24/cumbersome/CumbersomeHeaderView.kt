package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate

class CumbersomeHeaderView(override val view: View) : ViewHolderDelegate<UiCumbersomeHeader> {
    private val titleView = view.findViewById<TextView>(R.id.universe_header_title)

    override fun bindItem(item: UiCumbersomeHeader) {
        titleView.text = item.title
    }
}