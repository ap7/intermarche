package com.intermarche.moninter.ui.home.view

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.widget.GATagConstraintLayout
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.onDetached
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.show

class ProspectusesViewManager(private val view: View,
                              private val onProspectusSelected: (UiHomeProspectus, Int) -> Unit,
                              private val onRetrySelected: () -> Unit) {

    private val listViewContainer by view.bindView<View>(R.id.home_prospectuses_list_container)
    private val listView by view.bindView<ViewGroup>(R.id.home_prospectuses_list)
    private val emptyImageView by view.bindView<View>(R.id.home_prospectuses_empty_image)
    private val emptyTextView by view.bindView<View>(R.id.home_prospectuses_empty_text)
    private val errorImageView by view.bindView<View>(R.id.home_prospectuses_error_image)
    private val errorTextView by view.bindView<View>(R.id.home_prospectuses_error_text)
    private val errorRetryView by view.bindView<View>(R.id.home_prospectuses_error_retry)
    private val loadingView by view.bindView<View>(R.id.home_prospectuses_loading)
    private val allViews by lazy { listOf(emptyImageView, emptyTextView, listViewContainer, errorImageView, errorTextView, errorRetryView, loadingView) }
    private var firstAnimationPlayed = false
    fun bindProspectuses(prospectusList: List<UiHomeProspectus>) {
        reset()
        if (prospectusList.isEmpty()) {
            emptyImageView.show()
            emptyTextView.show()
        } else {

             // Fill views
            listView.removeAllViews()
            prospectusList.map { prospectus ->
                ProspectusViewManager(
                        view = listView.inflate(if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.layout.home_prospectus_list_item else R.layout.home_prospectus_list_item_legacy, false),
                        uiHomeProspectus = prospectus,
                        onProspectusSelected = onProspectusSelected
                )
            }.forEachIndexed { index, prospectusViewManager ->
                listView.addView(prospectusViewManager.view)
                prospectusViewManager.initialize(index)
            }
            if (LocalFeatureFlipping.isFeatureActivated(HOME_V2) && !firstAnimationPlayed) {
                listViewContainer.expand()
                firstAnimationPlayed = true
            } else {
                listViewContainer.show(true)
            }

        }
    }

    fun onLoading() {
        reset()
        loadingView.show()
    }

    fun onError() {
        reset()
        view.apply {
            setOnClickListener { onRetrySelected() }
            isClickable = true
            isFocusable = true
        }
        errorImageView.show()
        errorTextView.show()
        errorRetryView.show()
    }

    private fun reset() {
        allViews.forEach { it.go() }
        view.apply {
            removeOnClickListener()
            isClickable = false
            isFocusable = false
        }
    }

    fun hideProspectuses(hide: Boolean) {
        if (hide) {
            view.go(true)
        } else {
            view.show(true)
        }

    }
}

private class ProspectusViewManager(val view: View,
                                    private val uiHomeProspectus: UiHomeProspectus,
                                    private val onProspectusSelected: (UiHomeProspectus, Int) -> Unit) {

    private val thumbnailView by view.bindView<ImageView>(if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.id.home_prospectuses_item_thumbnail else R.id.home_prospectuses_item_thumbnail_legacy)
    private val validityView by view.bindView<TextView>(if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.id.home_prospectuses_item_validity else R.id.home_prospectuses_item_validity_legacy)
    private val nameView by view.bindView<TextView>(if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) R.id.home_prospectuses_item_name else R.id.home_prospectuses_item_name_legacy)

    fun initialize(position: Int) {
        if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) {
            if (view is GATagConstraintLayout){
                view.eventLabel=uiHomeProspectus.name
            }
            thumbnailView.post {
                Glide.with(thumbnailView.context).load(uiHomeProspectus.thumbnailUrl).apply(RequestOptions().override(thumbnailView.width, thumbnailView.height)).into(thumbnailView)
            }
        } else {
            thumbnailView.apply {
                loadUrl(uiHomeProspectus.thumbnailUrl).let { cancel -> onDetached { cancel() } }
            }
        }
        validityView.text = uiHomeProspectus.validity
        nameView.text = uiHomeProspectus.name
        if (view is GATagConstraintLayout){
            view.eventLabel=uiHomeProspectus.homeProspectus.name
        }
        view.setOnClickListener { onProspectusSelected(uiHomeProspectus, position) }
    }
}


