package com.intermarche.moninter.ui.widget

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.util.AttributeSet
import android.view.View

class EmptyRecyclerView(context: Context, attrs: AttributeSet? = null) : RecyclerView(context, attrs) {

    var emptyView: View? = null
        set(value) {
            field = value
            updateEmptyView()
        }

    private var dataObserver = object : AdapterDataObserver() {
        override fun onChanged() {
            updateEmptyView()
        }

        override fun onItemRangeChanged(positionStart: Int, itemCount: Int) {
            updateEmptyView()
        }

        override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
            updateEmptyView()
        }

        override fun onItemRangeMoved(fromPosition: Int, toPosition: Int, itemCount: Int) {
            updateEmptyView()
        }

        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            updateEmptyView()
        }

        override fun onItemRangeChanged(positionStart: Int, itemCount: Int, payload: Any?) {
            updateEmptyView()
        }
    }

    override fun setAdapter(adapter: Adapter<*>?) {
        getAdapter()?.unregisterAdapterDataObserver(dataObserver)
        adapter?.registerAdapterDataObserver(dataObserver)
        super.setAdapter(adapter)
        updateEmptyView()
    }

    private fun updateEmptyView() {
        if (emptyView != null && adapter != null) {
            val showEmptyView = adapter.itemCount == 0
            emptyView!!.visibility = if (showEmptyView) View.VISIBLE else View.GONE
            visibility = if (showEmptyView) View.GONE else View.VISIBLE
        }
    }
}