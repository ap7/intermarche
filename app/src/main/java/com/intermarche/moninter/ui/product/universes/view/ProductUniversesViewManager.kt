package com.intermarche.moninter.ui.product.universes.view

import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.product.universes.UiCategory
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.cancelUrlLoading
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.unsafeLazy

class ProductUniversesViewManager(view: View) {

    private val listView by unsafeLazy {
        view.findViewById<EmptyRecyclerView>(R.id.universe_list).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ProductUniversesViewManager.adapter
        }
    }
    private val adapter by unsafeLazy { ArrayAdapter(SimpleDelegate(R.layout.product_universes_item, ::ItemView)) }
    private val loadingView by unsafeLazy { view.findViewById<View>(R.id.universe_loading) }
    private val emptyView by unsafeLazy { view.findViewById<View>(R.id.universe_empty_view) }

    init {
        listView.emptyView = loadingView
    }

    fun setData(items: List<UiCategory>) {
        loadingView.hide()
        listView.emptyView = emptyView
        adapter.setItems(items)
    }


    /* ***************** */
    /*      ItemView     */
    /* ***************** */

    class ItemView(override val view: View) : ViewHolderDelegate<UiCategory> {
        private val nameView by view.bindView<TextView>(R.id.universe_name)
        private val imageView by view.bindView<ImageView>(R.id.universe_image)

        override fun bindItem(item: UiCategory) {
            nameView.text = item.name
            // TODO load image : imageView.loadUrl(item.imageUrl, ImageOption.ROUNDED_CORNERS)
        }

        override fun unbindItem() {
            imageView.cancelUrlLoading()
        }
    }
}