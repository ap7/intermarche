package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording

class CumbersomeHeaderView(override val view: View) : ViewHolderDelegate<UiCumbersomeHeader> {
    private val countView = view.findViewById<TextView>(R.id.cumbersome_list_header_count)

    override fun bindItem(item: UiCumbersomeHeader) {
        countView.wording = item.count
    }
}
