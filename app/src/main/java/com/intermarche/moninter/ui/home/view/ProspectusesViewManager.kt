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
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.onDetached
import com.intermarche.moninter.utils.show
import timber.log.Timber

class ProspectusesViewManager(view: View,
                              private val onProspectusSelected: (UiProspectus) -> Unit) {

    private val listViewContainer by view.bindView<View>(R.id.home_prospectuses_list_container)
    private val listView by view.bindView<ViewGroup>(R.id.home_prospectuses_list)
    private val emptyImageView by view.bindView<View>(R.id.home_prospectuses_empty_image)
    private val emptyTextView by view.bindView<View>(R.id.home_prospectuses_empty_text)
    private val loadingView by view.bindView<View>(R.id.home_prospectuses_loading)
    private val allViews by lazy { listOf(emptyImageView, emptyTextView, listViewContainer, loadingView) }

    fun bindProspectuses(prospectusList: List<UiProspectus>) {
        allViews.hide()
        if (prospectusList.isEmpty()) {
            emptyImageView.show()
            emptyTextView.show()
        } else {
            listViewContainer.show()
            // Fill views
            prospectusList.fold(listView.apply { removeAllViews() }, { acc, prospectus ->
                acc.apply {
                    addView(R.layout.home_prospectus_list_item).also { view -> ProspectusViewManager(view, prospectus, onProspectusSelected) }
                }
            })
        }
    }

    fun onLoading() {
        allViews.hide()
        loadingView.show()
    }

    fun onError() {
        allViews.hide()
        Timber.d("ProspectusesViewManager.onError")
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

private fun Iterable<View>.hide() = forEach { it.go() }

