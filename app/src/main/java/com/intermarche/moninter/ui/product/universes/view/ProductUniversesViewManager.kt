package com.intermarche.moninter.ui.product.universes.view

import android.support.v7.widget.LinearLayoutManager
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.loadResource
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.unsafeLazy

class ProductUniversesViewManager(view: View, onCategoryClick: (UiCategory) -> Unit, private val onChangeStore: () -> Unit) {

    private val listView by unsafeLazy {
        view.findViewById<EmptyRecyclerView>(R.id.universe_list).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ProductUniversesViewManager.adapter
        }
    }
    private val adapter by unsafeLazy {
        ArrayAdapter(SimpleDelegate(R.layout.product_universes_item,
                                    { view -> ItemView(view, onCategoryClick) }))
    }
    private val loadingView by unsafeLazy { view.findViewById<View>(R.id.universe_loading) }
    private val emptyView by unsafeLazy { view.findViewById<View>(R.id.universe_empty_view) }
    private val noStoreView by unsafeLazy {
        view.inflateStub<ViewGroup>(R.id.universe_not_ecommerce_stub).apply {
            findViewById<Button>(R.id.universe_change_store).setOnClickListener { this@ProductUniversesViewManager.onChangeStore() }
        }
    }

    init {
        listView.emptyView = loadingView
    }

    fun setData(items: List<UiCategory>) {
        resetState()
        listView.emptyView = emptyView
        adapter.setItems(items)
    }

    fun setNotECommerce() {
        resetState()
        listView.emptyView = noStoreView
        adapter.setItems(emptyList())
    }

    private fun resetState() {
        loadingView.hide()
        emptyView.hide()
        noStoreView.hide()
    }


    /* ***************** */
    /*      ItemView     */
    /* ***************** */

    class ItemView(override val view: View,
                   private val onClick: (UiCategory) -> Unit) : ViewHolderDelegate<UiCategory> {
        private val nameView by view.bindView<TextView>(R.id.universe_name)
        private val imageView by view.bindView<ImageView>(R.id.universe_image)

        override fun bindItem(item: UiCategory) {
            item.apply {
                nameView.text = name
                imageView.loadResource(imageResId,
                                       ImageOption.placeholder(R.drawable.bg_universe_placeholder))
                view.setOnClickListener { onClick(this) }
            }
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }

}

