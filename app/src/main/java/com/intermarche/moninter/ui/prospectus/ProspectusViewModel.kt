package com.intermarche.moninter.ui.prospectus

import android.content.Context
import android.databinding.BaseObservable
import android.databinding.ObservableArrayList
import android.databinding.ObservableField
import android.support.v7.widget.GridLayoutManager
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.getColorCompat

class ProspectusViewModel(val context: Context,
                          val title: String,
                          val prospectus: Prospectus,
                          private val onItemClick: ((ProspectusPage) -> Unit)? = null,
                          private val onSinglePageChoosen: ((Int) -> Unit)? = null) {


    //================================================
    // Single Page Viewer
    //================================================

    var pagePositionDisplay = ObservableField("1/${prospectus.pages.count()}")
    var firstPageShown: Int = 1
        private set
    private var lastPageShown: Int = 1

    fun updatePagePosition(firstPageShown: Int, lastPageShown: Int = firstPageShown) {
        this.firstPageShown = firstPageShown
        this.lastPageShown = lastPageShown
        if (firstPageShown != lastPageShown) pagePositionDisplay.set("${firstPageShown + 1}-${lastPageShown + 1}/${prospectus.pages.count()}")
        else pagePositionDisplay.set("${firstPageShown + 1}/${prospectus.pages.count()}")
    }

    var pagesUrl = prospectus.pages.map { it.pageImageUrl }


    //================================================
    // Gridlayout Page viewer
    //================================================

    val headerGridTint = ObservableField(context.getColorCompat(R.color.black))
    val headerSinglePageTint = ObservableField(context.getColorCompat(R.color.black))

    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    val prospectusPagesViewModel = ObservableArrayList<AutobindedViewModel>().apply {
        addAll(prospectus.pages.map { ProspectusPageViewModel(it, onItemClick = onItemClick) })
    }

    fun onSinglePageChoosen(view: View) {
        onSinglePageChoosen?.invoke(firstPageShown)
        headerGridTint.set(context.getColorCompat(R.color.black))
        headerSinglePageTint.set(context.getColorCompat(R.color.intermarche_red))
    }

    fun onGridPageChoosen() {
        headerGridTint.set(context.getColorCompat(R.color.intermarche_red))
        headerSinglePageTint.set(context.getColorCompat(R.color.black))
    }
}

class ProspectusPageViewModel(val item: ProspectusPage,
                              private val onItemClick: ((ProspectusPage) -> Unit)? = null,
                              override val layout: Int = R.layout.prospectus_page_item,
                              override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {
    val imageUrl = item.pageImageUrl

    fun onProspectusPageClick(view: View) {
        onItemClick?.invoke(item)
    }
}
