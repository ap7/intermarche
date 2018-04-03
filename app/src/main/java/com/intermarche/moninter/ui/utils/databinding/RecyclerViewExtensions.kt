package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.databinding.BindingAdapter
import android.databinding.DataBindingUtil
import android.databinding.ViewDataBinding
import android.support.annotation.LayoutRes
import android.support.v7.util.DiffUtil
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ItemDecoration
import android.support.v7.widget.RecyclerView.VERTICAL
import android.support.v7.widget.RecyclerView.ViewHolder
import android.view.LayoutInflater
import android.view.ViewGroup
import com.intermarche.moninter.BR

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

@BindingAdapter("autobind", "diffUtilCallback", requireAll = false)
//fun autobind(recycler: RecyclerView, autobindedViewModels: List<AutobindedViewModel>?, diffCallback: ((List<AutobindedViewModel>, List<AutobindedViewModel>) -> DiffUtil.Callback)?) {
fun autobind(recycler: RecyclerView,
             new: List<AutobindedViewModel>?,
             diffCallback: ((List<AutobindedViewModel>, List<AutobindedViewModel>) -> DiffUtil.Callback)? = null) {
    if (recycler.layoutManager == null) {
        recycler.layoutManager = LinearLayoutManager(recycler.context, VERTICAL, false)
    }
    if (recycler.adapter == null || recycler.adapter !is AutobindedViewModelAdapter) {
        recycler.adapter = AutobindedViewModelAdapter(recycler.context)
    }
    (recycler.adapter!! as AutobindedViewModelAdapter).apply {
        replaceData(new.orEmpty(), null)/*diffCallback?.let {
            DiffUtil.calculateDiff(it(viewModels, new.orEmpty()), false)
        })*/
    }
}

@BindingAdapter("itemDecoration")
fun setItemDecoration(recycler: RecyclerView, itemsDecoration: Collection<ItemDecoration>) {
    itemsDecoration.onEach { recycler.addItemDecoration(it) }
}

class GenericViewModelAdapter(context: Context) : RecyclerView.Adapter<GenericViewHolder>() {

    private val inflater = LayoutInflater.from(context)

    @LayoutRes var template: Int = 0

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

    fun replaceData(contentModels: List<AutobindedViewModel>, diff: DiffUtil.DiffResult? = null) {
        viewModels.clear()
        viewModels.addAll(contentModels)
        diff?.apply { dispatchUpdatesTo(this@AutobindedViewModelAdapter) } ?: notifyDataSetChanged()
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
}
