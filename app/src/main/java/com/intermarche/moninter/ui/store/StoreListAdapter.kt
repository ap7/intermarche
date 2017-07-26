package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreCellLayout.OnStoreClickListener
import com.intermarche.moninter.ui.store.StoreListAdapter.ViewType.HEADER
import com.intermarche.moninter.ui.store.StoreListAdapter.ViewType.STORE_CELL
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFilterClickListener
import com.intermarche.moninter.utils.inflate

class StoreListAdapter(private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    var onStoreClickListener: OnStoreClickListener? = null
    var onFilterClickListener: OnFilterClickListener? = null

    var data: Collection<StoreCellLayout.Model>?
        get() = stores
        set(value) {
            stores.apply {
                clear()
                value?.let { addAll(it) }
            }
            notifyDataSetChanged()
        }

    var myStoreId: String? = null

    private val stores = arrayListOf<StoreCellLayout.Model>()

    private enum class ViewType {
        HEADER, STORE_CELL
    }

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): ViewHolder {
        return when (ViewType.values()[viewType]) {
            HEADER -> HeaderViewHolder(context.inflate(R.layout.store_locator_store_list_header, parent) as StoreListHeaderLayout)
            STORE_CELL -> StoreViewHolder(context.inflate(R.layout.store_locator_store_cell, parent) as StoreCellLayout)
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is StoreViewHolder -> holder.view.apply {
                stores[position - 1].let {
                    bind(it, !myStoreId.isNullOrBlank() && myStoreId.equals(it.storeId))
                }
                onStoreClickListener = this@StoreListAdapter.onStoreClickListener
            }
            is HeaderViewHolder -> holder.view.apply {
                bind(stores.size)
                onFilterClickListener = this@StoreListAdapter.onFilterClickListener
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (position) {
            0 -> ViewType.HEADER.ordinal
            else -> ViewType.STORE_CELL.ordinal
        }
    }

    override fun getItemCount() = stores.size + 1

    class StoreViewHolder(val view: StoreCellLayout) : ViewHolder(view)
    class HeaderViewHolder(val view: StoreListHeaderLayout) : ViewHolder(view)
}