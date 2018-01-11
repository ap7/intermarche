package com.intermarche.moninter.ui.widget

import android.support.annotation.LayoutRes
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.Adapter
import android.support.v7.widget.RecyclerView.AdapterDataObserver
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R

/**
 * Recycler adapter that adds paging capabilities.
 */
class PagingRecyclerAdapter<T : RecyclerView.ViewHolder>(
        private val adapter: RecyclerView.Adapter<T>,
        private val refreshCallbacks: RefreshCallbacks,
        private @LayoutRes val loadingLayout: Int = R.layout.view_loading
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_LOADER_HOLDER: Int = 498732312 // Random Int, to be replaced by dynamic value if necessary
    }

    private val observerAdapter = RelayAdapterObserver(adapter = this, defaultOnChangeBehavior = { isLoading = false })

    var maxItems = 0
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    private var isLoading = false

    init {
        adapter.registerAdapterDataObserver(observerAdapter)
    }

    override fun getItemCount(): Int {
        val itemCount = adapter.itemCount
        return if (itemCount < maxItems) {
            itemCount + 1 // Add a loader view at bottom
        } else {
            itemCount
        }
    }

    override fun getItemViewType(position: Int): Int =
            if (position >= adapter.itemCount) {
                TYPE_LOADER_HOLDER
            } else {
                adapter.getItemViewType(position)
            }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
            when (viewType) {
                TYPE_LOADER_HOLDER -> createLoadingHolder(parent)
                else -> adapter.onCreateViewHolder(parent, viewType)
            }

    private fun createLoadingHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return LoadingHolder(inflater.inflate(loadingLayout, parent, false))
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) =
            when (holder) {
                is LoadingHolder -> {
                } // DO nothing
                else -> adapter.onBindViewHolder(holder as T, position)
            }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder?) {
        super.onViewAttachedToWindow(holder)
        if (!isLoading && holder is LoadingHolder) {
            isLoading = true
            refreshCallbacks.onLoadNext(holder.adapterPosition)
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView?) {
        adapter.registerAdapterDataObserver(observerAdapter)
        super.onAttachedToRecyclerView(recyclerView)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView?) {
        super.onDetachedFromRecyclerView(recyclerView)
        adapter.unregisterAdapterDataObserver(observerAdapter)
    }

    /**
     * Callbacks that will be invoked whenever end of layout is reached
     */
    interface RefreshCallbacks {
        fun onLoadNext(nextPosition: Int)
    }

}

/**
 * Simple adapter that observes events on delegate adapter, in order to dispatch them to own observers.
 */
private class RelayAdapterObserver(private val adapter: Adapter<*>, private val defaultOnChangeBehavior: () -> Unit = {}) : AdapterDataObserver() {

    override fun onChanged() {
        defaultOnChangeBehavior()
        adapter.notifyDataSetChanged()
    }

    override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
        defaultOnChangeBehavior()
        adapter.notifyItemRangeRemoved(positionStart, itemCount)
    }

    override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
        defaultOnChangeBehavior()
        adapter.notifyItemRangeInserted(positionStart, itemCount)
    }

    override fun onItemRangeChanged(positionStart: Int, itemCount: Int) {
        defaultOnChangeBehavior()
        adapter.notifyItemRangeChanged(positionStart, itemCount)
    }

    override fun onItemRangeChanged(positionStart: Int, itemCount: Int, payload: Any?) {
        defaultOnChangeBehavior()
        adapter.notifyItemRangeChanged(positionStart, itemCount, payload)
    }

}


/**
 * Loading holder that doew nothing but show a loader (or a text or anything)
 */
class LoadingHolder(itemView: View) : RecyclerView.ViewHolder(itemView)