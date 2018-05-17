package com.intermarche.moninter.ui.shared.views

import android.database.DataSetObserver
import java.util.concurrent.CopyOnWriteArrayList


interface OptionsAdapter<T> {
    var items: List<T>

    fun unregisterDataSetObserver(observer: DataSetObserver) {}
    fun registerDataSetObserver(observer: DataSetObserver) {}
}

class EmptyOptionsAdapter<T> : OptionsAdapter<T> {
    override var items: List<T> = emptyList()
}

class ArrayOptionsAdapter<T : Any>(items: List<T>) : OptionsAdapter<T> {

    private val observers = CopyOnWriteArrayList<DataSetObserver>()
    override var items: List<T> = items
        set(value) {
            field = value.toList()
            observers.forEach { it.onChanged() }
        }

    override fun registerDataSetObserver(observer: DataSetObserver) {
        if (!observers.contains(observer)) observers += observer
    }

    override fun unregisterDataSetObserver(observer: DataSetObserver) {
        observers -= observer
    }
}

val <T> OptionsAdapter<T>.size
    get() = items.size
val <T> OptionsAdapter<T>.isEmpty
    get() = size == 0

