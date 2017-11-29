package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.support.v4.widget.DrawerLayout
import android.support.v4.widget.TextViewCompat
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckedTextView
import android.widget.ListView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.domain.product.SortOrder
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

    class SortOrderAdapter(val context: Context) : BaseAdapter() {
        private val data = SortOrder.values()

        override fun getView(position: Int, view: View?, parent: ViewGroup?): View {
            val convertView = view?.let { it as CheckedTextView } ?: context.inflate(R.layout.search_sort_order_item, parent) as CheckedTextView
            TextViewCompat.setTextAppearance(convertView,
                                             if (convertView.isChecked) R.style.AppTheme_TextAppearance_Title_H4 else R.style.AppTheme_TextAppearance_Black)
            return convertView.apply {
                setText(when (data[position]) {
                            SortOrder.DEFAULT -> R.string.search_sort_default
                            SortOrder.PRICE_ASC -> R.string.search_sort_price_asc
                            SortOrder.PRICE_DESC -> R.string.search_sort_price_desc
                            SortOrder.CAP_ASC -> R.string.search_sort_price_cap_asc
                            SortOrder.CAP_DESC -> R.string.search_sort_price_cap_desc
                        })
            }
        }

        override fun getItem(position: Int): SortOrder {
            return data[position]
        }

        override fun getItemId(position: Int): Long {
            return data[position].ordinal.toLong()
        }

        override fun getCount(): Int {
            return data.size
        }
    }
}