package com.intermarche.moninter.ui.prospectus

import android.content.Context
import android.databinding.BaseObservable
import android.databinding.ObservableField
import android.databinding.ObservableInt
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.getColorCompat

class ProspectusViewModel(val title: String,
                          val prospectus: Prospectus,
                          private val onItemClick: ((ProspectusPage) -> Unit)? = null,
                          private val onSinglePageChosen: ((Int) -> Unit)? = null) {


    //================================================
    // Single Page Viewer
    //================================================

    var pagePositionDisplay = ObservableField("1/${prospectus.pages.count()}")
    var firstPageShown: Int = 1
        private set
    private var lastPageShown: Int = 1

    fun onScroll(recyclerView: RecyclerView) {
        (recyclerView.layoutManager as? GridLayoutManager)?.let {
            updatePagePosition(it.findFirstVisibleItemPosition(), it.findLastVisibleItemPosition())
        }
    }

    fun updatePagePosition(firstPageShown: Int, lastPageShown: Int = firstPageShown) {
        this.firstPageShown = firstPageShown
        this.lastPageShown = lastPageShown
        if (firstPageShown != lastPageShown) pagePositionDisplay.set("${firstPageShown + 1}-${lastPageShown + 1}/${prospectus.pages.count()}")
        else pagePositionDisplay.set("${firstPageShown + 1}/${prospectus.pages.count()}")
    }

    val pagesUrl = prospectus.pages.map { it.pageImageUrl }


    //================================================
    // Gridlayout Page viewer
    //================================================

    val headerGridTint = ObservableInt(0)
    val headerSinglePageTint = ObservableInt(0)

    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    val prospectusPagesViewModel: List<AutobindedViewModel> =
            prospectus.pages.map { ProspectusPageViewModel(it, onItemClick = onItemClick) }

    fun onSinglePageChoosen(view: View) {
        onSinglePageChosen?.invoke(firstPageShown)
        headerGridTint.set(view.context.getColorCompat(R.color.black))
        headerSinglePageTint.set(view.context.getColorCompat(R.color.intermarche_red))
    }

    fun onGridPageChoosen(context: Context) {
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
