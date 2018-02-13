package com.intermarche.moninter.ui.shared.views.product.sort

import android.content.Context
import android.support.v4.widget.DrawerLayout
import android.support.v4.widget.TextViewCompat
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckedTextView
import android.widget.ListView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.utils.inflate

class SortOrderDrawerManager(private val sortDrawer: DrawerLayout, private val contentView: ViewGroup) {

    var onSortChangedListener: ((Sort) -> Unit)? = null

    private val itemListView = LayoutInflater.from(contentView.context).inflate(R.layout.search_sort, contentView, false) as ListView
    private val adapter = SortOrderAdapter(sortDrawer.context)

    init {
        itemListView.apply {
            addHeaderView(sortDrawer.context.inflate(R.layout.search_sort_header), null, false)
            adapter = this@SortOrderDrawerManager.adapter
            setOnItemClickListener { _, _, position, _ ->
                onSortChangedListener?.invoke(adapter.getItem(position) as Sort)
                this@SortOrderDrawerManager.adapter.notifyDataSetChanged()
                closeDrawer()
            }
            setItemChecked(1, true)
        }
    }

    fun closeDrawer() {
        sortDrawer.post { sortDrawer.closeDrawer(Gravity.END) }
    }

    fun isDrawerOpen(): Boolean = sortDrawer.isDrawerOpen(Gravity.END)

    fun openDrawer() {
        contentView.removeAllViews()
        contentView.addView(itemListView)
        sortDrawer.openDrawer(Gravity.END)
    }

    class SortOrderAdapter(val context: Context) : BaseAdapter() {
        private val data = Sort.values()

        override fun getView(position: Int, view: View?, parent: ViewGroup?): View {
            val convertView = view?.let { it as CheckedTextView } ?: context.inflate(R.layout.search_sort_order_item, parent) as CheckedTextView
            TextViewCompat.setTextAppearance(convertView,
                                             if (convertView.isChecked) R.style.AppTheme_TextAppearance_Title_H4 else R.style.AppTheme_TextAppearance_Black)
            return convertView.apply {
                setText(when (data[position]) {
                            Sort.DEFAULT -> R.string.search_sort_default
                            Sort.PRICE_ASCENDING -> R.string.search_sort_price_asc
                            Sort.PRICE_DESCENDING -> R.string.search_sort_price_desc
                            Sort.PRICE_PER_KILO_ASCENDING -> R.string.search_sort_price_cap_asc
                            Sort.PRICE_PER_KILO_DESCENDING -> R.string.search_sort_price_cap_desc
                        })
            }
        }

        override fun getItem(position: Int): Sort {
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