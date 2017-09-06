package com.intermarche.moninter.ui.search

import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.widget.ListView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.data.ProductRepository.SortOrder
import com.intermarche.moninter.utils.inflate

class SortDrawerManager(private val sortDrawer: DrawerLayout) {

    var onSortChangedListener: ((SortOrder) -> Unit)? = null

    private val itemListView = sortDrawer.findViewById<ListView>(id.search_sort_list_view)
    private val adapter = SortOrderAdapter(sortDrawer.context)

    private var invokeListener = true

    init {
        sortDrawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        itemListView.apply {
            addHeaderView(sortDrawer.context.inflate(R.layout.search_sort_header))
            adapter = this@SortDrawerManager.adapter
            setOnItemClickListener { _, _, position, _ ->
                if (invokeListener) onSortChangedListener?.invoke(adapter.getItem(position) as SortOrder)
                this@SortDrawerManager.adapter.notifyDataSetChanged()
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