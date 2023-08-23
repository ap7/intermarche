package com.intermarche.moninter.ui.utils

import androidx.databinding.ListChangeRegistry
import androidx.databinding.ObservableList
import androidx.databinding.ObservableList.OnListChangedCallback

class ObservableTransactionalList<T> private constructor(private val delegate: ArrayList<T>) :
    MutableList<T> by delegate, ObservableList<T> {

    constructor() : this(ArrayList())

    @Transient
    private var mListeners = ListChangeRegistry()

    override fun addOnListChangedCallback(callback: OnListChangedCallback<out ObservableList<T>>?) {
        mListeners.add(callback)
    }

    override fun removeOnListChangedCallback(
        callback: OnListChangedCallback<out ObservableList<T>>?,
    ) {
        mListeners.remove(callback)
    }

    override fun add(element: T): Boolean {
        delegate.add(element)
        notifyAdd(size - 1, 1)
        return true
    }

    override fun add(index: Int, element: T) {
        delegate.add(index, element)
        notifyAdd(index, 1)
    }

    override fun addAll(elements: Collection<T>): Boolean {
        val oldSize = size
        val added = delegate.addAll(elements)
        if (added) {
            notifyAdd(oldSize, size - oldSize)
        }
        return added
    }

    override fun addAll(index: Int, elements: Collection<T>): Boolean {
        val added = delegate.addAll(index, elements)
        if (added) {
            notifyAdd(index, elements.size)
        }
        return added
    }

    override fun clear() {
        val oldSize = size
        delegate.clear()
        if (oldSize != 0) {
            notifyRemove(0, oldSize)
        }
    }

    override fun removeAt(index: Int): T {
        val item = delegate.removeAt(index)
        notifyRemove(index, 1)
        return item
    }

    override fun remove(element: T): Boolean {
        val index = indexOf(element)
        return if (index >= 0) {
            removeAt(index)
            true
        } else {
            false
        }
    }

    override fun set(index: Int, element: T): T {
        val current = delegate.set(index, element)
        mListeners.notifyChanged(this, index, 1)
        return current
    }

    private fun notifyAdd(start: Int, count: Int) {
        mListeners.notifyInserted(this, start, count)
    }

    private fun notifyRemove(start: Int, count: Int) {
        mListeners.notifyRemoved(this, start, count)
    }

    /* *********************************************
     * Utility methods
     * *********************************************/

    fun doInTransaction(closure: ArrayList<T>.() -> Unit) {
        val oldSize = size
        delegate.closure()
        val newSize = size

        when {
            oldSize == newSize -> mListeners.notifyChanged(this, 0, newSize)
            oldSize < newSize -> {
                mListeners.notifyChanged(this, 0, oldSize)
                mListeners.notifyInserted(this, oldSize, newSize - oldSize)
            }
            oldSize < newSize -> {
                mListeners.notifyChanged(this, 0, newSize)
                mListeners.notifyRemoved(this, newSize, oldSize - newSize)
            }
        }
    }

    fun replaceAll(elements: Collection<T>) {
        doInTransaction {
            clear()
            addAll(elements)
        }
    }
}
