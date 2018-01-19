package com.intermarche.moninter.ui.home.view

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.UiProspectus
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.onDetached

class ProspectusesViewManager(view: View,
                              private val onProspectusSelected: (UiProspectus) -> Unit) {

    private val contentView by view.bindView<ViewGroup>(R.id.home_prospectuses)

    fun bindProspectuses(prospectuses: List<UiProspectus>) {
        prospectuses.fold(contentView.apply { removeAllViews() }, { acc, prospectus ->
            acc.apply {
                addView(R.layout.home_prospectus_list_item).also { view -> ProspectusViewManager(view, prospectus, onProspectusSelected) }
            }
        })
    }
}

private class ProspectusViewManager(view: View, uiProspectus: UiProspectus,
                                    onProspectusSelected: (UiProspectus) -> Unit) {

    private val thumbnailView by view.bindView<ImageView>(R.id.home_prospectuses_item_thumbnail)
    private val validityView by view.bindView<TextView>(R.id.home_prospectuses_item_validity)
    private val nameView by view.bindView<TextView>(R.id.home_prospectuses_item_name)

    init {
        thumbnailView.apply {
            loadUrl(uiProspectus.thumbnailUrl).let { cancel -> onDetached { cancel() } }
        }
        validityView.text = uiProspectus.validity
        nameView.text = uiProspectus.name
        view.setOnClickListener { onProspectusSelected(uiProspectus) }
    }
}

