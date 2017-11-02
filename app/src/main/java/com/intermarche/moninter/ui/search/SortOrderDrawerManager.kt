package com.intermarche.moninter.ui.search

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.widget.ListView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.domain.product.ProductRepository.SortOrder
import com.intermarche.moninter.utils.inflate

class SortOrderDrawerManager(private val sortDrawer: DrawerLayout) {

    var onSortChangedListener: ((SortOrder) -> Unit)? = null

    private val itemListView = sortDrawer.findViewById<ListView>(id.navigable_drawer_list_view)
    private val adapter = SortOrderAdapter(sortDrawer.context)

    init {
        itemListView.apply {
            addHeaderView(sortDrawer.context.inflate(R.layout.search_sort_header), null, false)
            adapter = this@SortOrderDrawerManager.adapter
            setOnItemClickListener { _, _, position, _ ->
                onSortChangedListener?.invoke(adapter.getItem(position) as SortOrder)
                this@SortOrderDrawerManager.adapter.notifyDataSetChanged()
                closeDrawer()
            }
            setItemChecked(1, true)
        }

    }

    private fun closeDrawer() {
        sortDrawer.post { sortDrawer.closeDrawer(Gravity.END) }
    }

    fun openDrawer() {
        sortDrawer.openDrawer(Gravity.END)
    }

}