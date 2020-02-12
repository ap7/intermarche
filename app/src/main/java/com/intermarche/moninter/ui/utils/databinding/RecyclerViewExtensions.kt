package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import timber.log.Timber


/**
 * Extensions for RecyclerView DataBinding
 */

@BindingAdapter("contentViewLayout", "contentModels", requireAll = true)
fun setViewAndModels(recycler: RecyclerView, @LayoutRes contentViewLayout: Int, contentModels: List<Any>?) {
    if (recycler.layoutManager == null) {
        recycler.layoutManager = LinearLayoutManager(recycler.context, VERTICAL, false)
    }
    if (recycler.adapter == null || recycler.adapter !is GenericViewModelAdapter) {
        recycler.adapter = GenericViewModelAdapter(recycler.context)
    }
    (recycler.adapter!! as GenericViewModelAdapter).apply {
        template = contentViewLayout
        replaceData(contentModels.orEmpty())
    }
}

@BindingAdapter("autobind", "layoutManager", "firstPosition", "lastPosition", "firstPositionChangedEvent", "lastPositionChangedEvent", "lastPositionReached", requireAll = false)
fun autobind(recycler: RecyclerView,
             autobindedViewModels: List<AutobindedViewModel>?,
             layoutManager: LayoutManager?,
             firstPosition: Int?,
             lastPosition: Int?,
             firstPositionChangedEvent: InverseBindingListener?,
             lastPositionChangedEvent: InverseBindingListener?,
             lastPositionReachedEvent: InverseBindingListener?) {
    recycler.layoutManager = layoutManager ?: LinearLayoutManager(recycler.context, VERTICAL, false)

    if (recycler.adapter == null || recycler.adapter !is AutobindedViewModelAdapter) {
        recycler.adapter = AutobindedViewModelAdapter(recycler.context)
    }
    (recycler.adapter!! as AutobindedViewModelAdapter).apply {
        replaceData(autobindedViewModels.orEmpty())
    }
    onScroll(
            recycler = recycler,
            firstPosition = firstPosition,
            lastPosition = lastPosition,
            firstPositionChangedEvent = firstPositionChangedEvent,
            lastPositionChangedEvent = lastPositionChangedEvent,
            lastPositionReached = lastPositionReachedEvent
    )
}

@BindingAdapter("itemDecoration")
fun setItemDecoration(recycler: RecyclerView, oldItemsDecoration: Collection<ItemDecoration>?, itemsDecoration: Collection<ItemDecoration>?) {
    oldItemsDecoration?.forEach { recycler.removeItemDecoration(it) }
    itemsDecoration?.forEach { recycler.addItemDecoration(it) }
}

private fun onScroll(recycler: RecyclerView, firstPosition: Int?, lastPosition: Int?, firstPositionChangedEvent: InverseBindingListener?, lastPositionChangedEvent: InverseBindingListener?, lastPositionReached: InverseBindingListener?) {
    if (recycler.getTag(R.id.binding_init_was_done) as? Boolean != true && (firstPositionChangedEvent != null || lastPositionChangedEvent != null || lastPositionReached != null)) {
        recycler.addOnScrollListener(object : OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                firstPositionChangedEvent?.onChange()
                lastPositionChangedEvent?.onChange()
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    lastPositionReached?.onChange()
                }
            }
        })
        recycler.setTag(R.id.binding_init_was_done, true)
    }

    when {
        firstPosition != null -> recycler.scrollToPosition(firstPosition)
        lastPosition != null -> recycler.scrollToPosition(lastPosition)
    }

}

@InverseBindingAdapter(attribute = "firstPosition", event = "firstPositionChangedEvent")
fun captureFirstPosition(view: RecyclerView): Int {
    val layoutManager = view.layoutManager
    return when (layoutManager) {
        is GridLayoutManager -> layoutManager.findFirstVisibleItemPosition()
        is LinearLayoutManager -> layoutManager.findFirstVisibleItemPosition()
        else -> 0.also { Timber.e("Could not find item position for unknown manager type ${layoutManager?.javaClass}") }
    }
}

@InverseBindingAdapter(attribute = "lastPosition", event = "lastPositionChangedEvent")
fun captureLastPosition(view: RecyclerView): Int {
    val layoutManager = view.layoutManager
    return when (layoutManager) {
        is GridLayoutManager -> layoutManager.findLastVisibleItemPosition()
        is LinearLayoutManager -> layoutManager.findLastVisibleItemPosition()
        else -> 0.also { Timber.e("Could not find item position for unknown manager type ${layoutManager?.javaClass}") }
    }
}


class GenericViewModelAdapter(context: Context) : RecyclerView.Adapter<GenericViewHolder>() {

    private val inflater = LayoutInflater.from(context)

    @LayoutRes
    var template: Int = 0

    val viewModels: MutableList<Any> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenericViewHolder {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, template, parent, false)

        return GenericViewHolder(binding)
    }

    override fun getItemCount(): Int = viewModels.size

    override fun onBindViewHolder(holder: GenericViewHolder, position: Int) {
        holder.data = viewModels[position]
    }

    fun replaceData(contentModels: List<Any>) {
        viewModels.clear()
        viewModels.addAll(contentModels)
        notifyDataSetChanged()
    }
}

class GenericViewHolder(private val binding: ViewDataBinding) : ViewHolder(binding.root) {

    var data: Any? = null
        set(value) {
            field = value
            binding.setVariable(BR.model, value)
            binding.executePendingBindings()
        }

}

class AutobindedViewModelAdapter(context: Context) : RecyclerView.Adapter<GenericAutobindedViewHolder>() {

    private val inflater = LayoutInflater.from(context)

    val viewModels: MutableList<AutobindedViewModel> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenericAutobindedViewHolder {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, viewType, parent, false)
        return GenericAutobindedViewHolder(binding)
    }

    override fun getItemCount(): Int = viewModels.size

    override fun getItemViewType(position: Int): Int {
        return viewModels[position].layout
    }

    override fun onBindViewHolder(holder: GenericAutobindedViewHolder, position: Int) {
        holder.data = viewModels[position]
    }

    fun replaceData(contentModels: List<AutobindedViewModel>) {
        viewModels.forEach {
            it.onCleared()
        }
        viewModels.clear()
        viewModels.addAll(contentModels)
        notifyDataSetChanged()
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }
}

class GenericAutobindedViewHolder(private val binding: ViewDataBinding) : ViewHolder(binding.root) {

    var data: AutobindedViewModel? = null
        set(value) {
            field = value
            if (value != null) {
                binding.setVariable(value.variable, value)
                binding.executePendingBindings()
            }
        }
}

interface AutobindedViewModel {
    val layout: Int
    val variable: Int
    fun onCleared() {}
}
