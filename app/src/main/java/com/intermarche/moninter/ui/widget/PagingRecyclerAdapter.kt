package com.intermarche.moninter.ui.widget

import android.content.Context
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.Button
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.State.ERROR
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.State.FINISHED
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.State.IDLE
import com.intermarche.moninter.ui.widget.PagingRecyclerAdapter.State.LOADING
import com.intermarche.moninter.utils.convertDpToPixel

/**
 * Recycler adapter that adds paging capabilities.
 */
class PagingRecyclerAdapter<T : RecyclerView.ViewHolder>(
    private val adapter: RecyclerView.Adapter<T>,
    private val refreshCallbacks: RefreshCallbacks,
    @LayoutRes private val loadingLayout: Int = R.layout.view_paging_adapter_default_loading
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_LOADER_HOLDER: Int =
            498732312 // Random Int, to avoid collision with other adapter view types
        const val TYPE_ERROR_HOLDER: Int =
            213237894 // Random Int, to be replaced by dynamic value if necessary
        const val TYPE_END_HOLDER: Int = TYPE_LOADER_HOLDER + 1
    }

    private val observerAdapter = RelayAdapterObserver(
        adapter = this,
        defaultOnCountChangeBehavior = { onDelegateAdapterCountChanged() }
    )

    var maxItems = 0
        set(value) {
            if (field == value) {
                // Do nothing
                return
            }
            field = value
            onDelegateAdapterCountChanged()
        }

    private var currentState: State = LOADING
        set(value) {
            val oldLayoutType = field.viewType
            field = value
            val newType = value.viewType
            when {
                oldLayoutType == newType -> {
                    // Nothing changed
                }
                else -> notifyItemChanged(adapter.itemCount)
            }
        }
    private var currentErrorMessage: CharSequence? = null

    private fun onDelegateAdapterCountChanged() {
        currentState = when {
            adapter.itemCount >= maxItems -> FINISHED
            else -> IDLE
        }
    }

    override fun getItemCount(): Int {
        return if (currentState == ERROR) adapter.itemCount + 1 else {
            if (adapter.itemCount == 0) 0 else adapter.itemCount + 1
        }
    }

    override fun getItemViewType(position: Int): Int =
        if (position >= adapter.itemCount) {
            currentState.viewType
        } else {
            adapter.getItemViewType(position)
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        when (viewType) {
            TYPE_LOADER_HOLDER -> createLoadingHolder(parent)
            TYPE_ERROR_HOLDER -> createErrorHolder(parent)
            TYPE_END_HOLDER -> createEndHolder(parent)
            else -> adapter.onCreateViewHolder(parent, viewType)
        }

    private fun createLoadingHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return LoadingHolder(inflater.inflate(loadingLayout, parent, false))
    }

    private fun createErrorHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ErrorHolder(
            itemView = inflater.inflate(
                R.layout.view_paging_adapter_error_message,
                parent,
                false
            ),
            onRetry = {
                currentState = LOADING
                refreshCallbacks.onRetry(it.adapterPosition)
            }
        )
    }

    private fun createEndHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val view = View(parent.context)
        view.layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, view.context.convertDpToPixel(64))
        view.setBackgroundResource(R.color.white)
        return EndHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) =
        when (holder) {
            is LoadingHolder, is EndHolder -> {
            } // DO nothing
            is ErrorHolder -> {
                holder.setErrorMessage(currentErrorMessage)
            }
            else -> adapter.onBindViewHolder(holder as T, position)
        }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)

        if (currentState != LOADING && holder is LoadingHolder) {
            currentState = LOADING
            refreshCallbacks.onLoadNext(holder.adapterPosition)
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        adapter.registerAdapterDataObserver(observerAdapter)
        super.onAttachedToRecyclerView(recyclerView)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        adapter.unregisterAdapterDataObserver(observerAdapter)
    }

    /**
     * Callbacks that will be invoked whenever end of layout is reached
     */
    interface RefreshCallbacks {
        fun onLoadNext(nextPosition: Int)
        fun onRetry(nextPosition: Int)
    }

    fun onError(message: CharSequence) {
        currentState = ERROR
        currentErrorMessage = message
    }

    enum class State(@LayoutRes val viewType: Int) {
        IDLE(TYPE_LOADER_HOLDER),
        LOADING(TYPE_LOADER_HOLDER),
        ERROR(TYPE_ERROR_HOLDER),
        FINISHED(TYPE_END_HOLDER)
    }
}

/**
 * Simple adapter that observes events on delegate adapter, in order to dispatch them to own observers.
 */
private class RelayAdapterObserver(
    private val adapter: RecyclerView.Adapter<*>,
    private val defaultOnCountChangeBehavior: () -> Unit = {}
) : RecyclerView.AdapterDataObserver() {

    override fun onChanged() {
        defaultOnCountChangeBehavior()
        adapter.notifyDataSetChanged()
    }

    override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
        defaultOnCountChangeBehavior()
        adapter.notifyItemRangeRemoved(positionStart, itemCount)
    }

    override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
        defaultOnCountChangeBehavior()
        adapter.notifyItemRangeInserted(positionStart, itemCount)
    }

    override fun onItemRangeChanged(positionStart: Int, itemCount: Int) {
        adapter.notifyItemRangeChanged(positionStart, itemCount)
    }

    override fun onItemRangeChanged(positionStart: Int, itemCount: Int, payload: Any?) {
        adapter.notifyItemRangeChanged(positionStart, itemCount, payload)
    }

    override fun onItemRangeMoved(fromPosition: Int, toPosition: Int, itemCount: Int) {
        (0 until itemCount).forEach { offset ->
            adapter.notifyItemMoved(fromPosition + offset, toPosition + offset)
        }
    }
}

/**
 * Loading holder that doew nothing but show a loader (or a text or anything)
 */
class LoadingHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

class ErrorHolder(itemView: View, onRetry: (ErrorHolder) -> Unit) : RecyclerView.ViewHolder(itemView) {

    private val errorTextView: TextView = itemView.findViewById(R.id.error_message)
    private val retryButton: Button = itemView.findViewById(R.id.retry_button)

    init {
        retryButton.setOnClickListener {
            onRetry(this)
        }
    }

    fun setErrorMessage(message: CharSequence?) {
        errorTextView.wording = message
    }
}

class EndHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

class UntilLastItemDividerItemDecoration(context: Context, orientation: Int) :
    DividerItemDecoration(context, orientation) {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        super.getItemOffsets(outRect, view, parent, state)
        val position = parent.getChildAdapterPosition(view)
        // hide the divider for the last child
        if (position >= state.itemCount - 1) {
            outRect.setEmpty()
        } else {
            super.getItemOffsets(outRect, view, parent, state)
        }
    }
}
