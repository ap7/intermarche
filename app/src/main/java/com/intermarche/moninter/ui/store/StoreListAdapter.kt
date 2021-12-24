package com.intermarche.moninter.ui.store

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreCellLayout.OnStoreClickListener
import com.intermarche.moninter.ui.store.StoreListAdapter.ViewType.HEADER
import com.intermarche.moninter.ui.store.StoreListAdapter.ViewType.STORE_CELL
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFavoriteClickListener
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFilterClickListener
import com.intermarche.moninter.utils.inflate

class StoreListAdapter(private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    var onStoreClickListener: OnStoreClickListener? = null
    var onFilterClickListener: OnFilterClickListener? = null
    var onFavoriteClickListener: OnFavoriteClickListener? = null
    var favoritesAreDisplayed: Boolean = false
    var userIsLoggedIn: Boolean = false
    var nbrStoreFilterSelected = 0
    var favoriteIsLoading: Boolean = false
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var data: Collection<StoreCellLayout.Model>?
        get() = stores
        set(value) {
            stores.apply {
                clear()
                value?.let { addAll(it) }
            }
            notifyDataSetChanged()
        }

    private val stores = arrayListOf<StoreCellLayout.Model>()

    private enum class ViewType {
        HEADER, STORE_CELL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (ViewType.values()[viewType]) {
            HEADER -> HeaderViewHolder(
                context.inflate(
                    R.layout.store_locator_store_list_header,
                    parent
                ) as StoreListHeaderLayout
            )
            STORE_CELL -> StoreViewHolder(
                context.inflate(
                    R.layout.store_locator_store_cell,
                    parent
                ) as StoreCellLayout
            )
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is StoreViewHolder -> holder.view.apply {
                bind(stores[position - 1], position - 1)
                onStoreClickListener = this@StoreListAdapter.onStoreClickListener
            }
            is HeaderViewHolder -> holder.view.apply {
                this.nbrSelectedFilter = nbrStoreFilterSelected
                bind(stores.size)
                onFilterClickListener = this@StoreListAdapter.onFilterClickListener
                userIsLoggedIn = this@StoreListAdapter.userIsLoggedIn
                favoriteIsLoading = this@StoreListAdapter.favoriteIsLoading
                if (userIsLoggedIn) {
                    favoritesAreDisplayed = this@StoreListAdapter.favoritesAreDisplayed
                    onFavoriteClickListener = this@StoreListAdapter.onFavoriteClickListener
                }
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
