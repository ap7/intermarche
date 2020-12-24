package com.intermarche.moninter.ui.shared.widget

import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.intermarche.moninter.databinding.CartHeaderBinding
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.inflate

abstract class RecyclerViewAdapter<T : Any>(private val delegate: AdapterDelegate<T>) : RecyclerView.Adapter<ViewHolder<T>>() {

    override fun getItemViewType(position: Int) = delegate.getItemViewType(getItem(position))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(delegate.createViewHolderDelegate(parent, viewType))

    override fun onBindViewHolder(holder: ViewHolder<T>, position: Int) = holder.bind(getItem(position))

    override fun onBindViewHolder(holder: ViewHolder<T>, position: Int, payloads: List<Any>) = holder.bind(getItem(position), payloads)

    abstract fun getItem(position: Int): T

    override fun onViewRecycled(holder: ViewHolder<T>) {
        super.onViewRecycled(holder)
        holder.unbind()
    }
}

class ViewHolder<in T : Any>(private val viewHolderDelegate: ViewHolderDelegate<T>)
    : RecyclerView.ViewHolder(viewHolderDelegate.view) {

    fun bind(item: T, payloads: List<Any>? = null) = viewHolderDelegate.bindItem(item)

    fun unbind() = viewHolderDelegate.unbindItem()
}

interface ViewHolderDelegate<in T : Any> {
    val view: View

    fun bindItem(item: T)

    fun unbindItem() {}
}

class DatabindingMixedDelegateItem(val viewModel: AutobindedViewModel) : Item {
    override val viewType: Int = viewModel.layout
}

class DatabindingViewHolderDelegate<T : DatabindingMixedDelegateItem>(override val view: View) : ViewHolderDelegate<T> {

    override fun bindItem(item: T) {
        DataBindingUtil.bind<ViewDataBinding>(view)!!.apply {
            setVariable(item.viewModel.variable, item.viewModel)
            executePendingBindings()
        }
    }
}

interface AdapterDelegate<in T : Any> {
    fun createViewHolderDelegate(parent: ViewGroup, viewType: Int): ViewHolderDelegate<T>

    fun getItemViewType(item: T) = 0
}

class ArrayAdapter<D : Any>(delegate: AdapterDelegate<D>,
                            private var itemList: MutableList<D> = mutableListOf<D>())
    : RecyclerViewAdapter<D>(delegate) {

    override fun getItemCount() = itemList.size

    override fun getItem(position: Int) = itemList[position]

    fun setItems(itemList: Collection<D>, notifyChanges: Boolean = true) {
        this.itemList = itemList.toMutableList()
        if (notifyChanges) notifyDataSetChanged()
    }

    fun addItems(itemList: Collection<D>, notifyChanges: Boolean = true) {
        val currentItemCount = itemCount
        if (currentItemCount == 0) {
            setItems(itemList)
        } else {
            this.itemList.addAll(itemList)
            if (notifyChanges) notifyItemRangeInserted(currentItemCount, itemCount - currentItemCount)
        }
    }

    fun getItems() = itemList.toList()

    fun removeItemAt(position: Int, notifyChanges: Boolean = true) {
        itemList.removeAt(position)
        if (notifyChanges) notifyItemRemoved(position)
    }

    fun addItemAt(item: D, position: Int, notifyChanges: Boolean = true) {
        itemList.add(position, item)
        if (notifyChanges) notifyItemInserted(position)
    }

    fun removeItems(itemList: List<D>, notifyChanges: Boolean = true) = this.itemList.removeAll(itemList, { if (notifyChanges) notifyItemRemoved(it) })
}

fun <D : Any> ArrayAdapter<D>.removeItem(item: D) {
    removeItemAt(getItems().indexOf(item))
}

class SimpleDelegate<in D : Any>(private val viewResId: Int, private val createViewHolder: (View) -> ViewHolderDelegate<D>)
    : AdapterDelegate<D> {
    override fun createViewHolderDelegate(parent: ViewGroup, viewType: Int) = createViewHolder(parent.inflate(viewResId))
}

class MixedDelegate<in D : Item>(vararg binderList: Binder<D, *>)
    : AdapterDelegate<D> {
    private val bindersByViewType = binderList.toSparseArray { it.viewType }

    override fun createViewHolderDelegate(parent: ViewGroup, viewType: Int) = bindersByViewType[viewType].createViewHolder(parent)

    override fun getItemViewType(item: D) = item.viewType

    interface Item {
        val viewType: Int
    }
}

data class ListItem<out T>(override val viewType: Int, val data: T) : MixedDelegate.Item

class Binder<D : Any, T : D>(val viewType: Int, private val viewResId: Int, private val createViewHolder: (View) -> ViewHolderDelegate<T>) {
    fun createViewHolder(parent: ViewGroup) = createViewHolder(parent.inflate(viewResId)) as ViewHolderDelegate<D>
}

private inline fun <T> Array<out T>.toSparseArray(keySelector: (T) -> Int): SparseArray<T> {
    val sparseArray = SparseArray<T>(size)
    for (element in this) {
        sparseArray.put(keySelector(element), element)
    }
    return sparseArray
}

private inline fun <T> MutableList<T>.removeAll(list: List<T>, onPostRemoval: (Int) -> Unit) {
    list.forEach {
        val index = indexOf(it)
        if (index >= 0) {
            removeAt(index)
            onPostRemoval(index)
        }
    }
}
