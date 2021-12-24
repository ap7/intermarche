package com.intermarche.moninter.ui.product.shelves.view

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.SimpleDelegate
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.EmptyRecyclerView
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.removeOnClickListener
import com.intermarche.moninter.utils.unsafeLazy

class ProductShelvesViewManager(view: View, onCategoryClick: (UiCategory) -> Unit) {

    private val listView by unsafeLazy {
        view.findViewById<EmptyRecyclerView>(R.id.shelve_list).apply {
            layoutManager = LinearLayoutManager(context)
            emptyView = this@ProductShelvesViewManager.emptyView
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }
    private val adapter by unsafeLazy {
        ArrayAdapter(
            SimpleDelegate(
                R.layout.product_shelves_item,
                { view -> ItemView(view, onCategoryClick) }
            )
        ).also { listView.adapter = it }
    }
    private val emptyView by unsafeLazy { view.findViewById<View>(R.id.shelve_empty_view) }

    fun setData(items: List<UiCategory>) {
        adapter.setItems(items)
    }

    /* ***************** */
    /*      ItemView     */
    /* ***************** */

    class ItemView(
        override val view: View,
        private val onClick: (UiCategory) -> Unit
    ) : ViewHolderDelegate<UiCategory> {
        private val nameView by view.bindView<TextView>(R.id.shelve_name)
        private val imageView by view.bindView<ImageView>(R.id.shelve_image)

        override fun bindItem(item: UiCategory) {
            nameView.wording = item.name
            imageView.loadUrl(item.imageUrl)
            view.setOnClickListener { onClick(item) }
        }

        override fun unbindItem() {
            view.removeOnClickListener()
        }
    }
}
