package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.database.DataSetObserver
import android.util.AttributeSet
import android.widget.RadioButton
import android.widget.RadioGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.clear
import com.intermarche.moninter.utils.optionAt
import java.util.concurrent.CopyOnWriteArrayList

class RadioGroupLayout(context: Context,
                       attrs: AttributeSet? = null) : RadioGroup(context, attrs) {

    private val onOptionChangeListeners = CopyOnWriteArrayList<OnOptionChangedListener>()

    private val adapterObserver = object : DataSetObserver() {
        override fun onChanged() {
            super.onChanged()
            updateOptions()
        }
    }

    var selectedOption: Any? = null
        private set(value) {
            field = value
            onOptionChangeListeners.forEach { it.invoke(this@RadioGroupLayout, value) }
        }

    var adapter: OptionAdapter = EmptyAdapter()
        set(value) {
            field.unregisterDataSetObserver(adapterObserver)
            field = value
            field.registerDataSetObserver(adapterObserver)
            updateOptions()
        }

    fun addOnOptionChangeListener(listener: OnOptionChangedListener) {
        if (!onOptionChangeListeners.contains(listener)) onOptionChangeListeners += listener
    }

    fun removeOnOptionChangeListener(listener: OnOptionChangedListener) {
        onOptionChangeListeners -= listener
    }

    fun selectOption(value: Any?) {
        value?.let {
            adapter.getItemValuePosition(it)?.let { position ->
                optionAt(position).isChecked = true
            } ?: throw IllegalArgumentException()
        } ?: clear()
    }

    private fun updateOptions() {
        removeAllViews()
        adapter.iterator.forEach { addOption(it.first, it.second, it.third) }
    }

    private fun addOption(layoutResId: Int, label: String, value: Any) {
        (addView(layoutResId) as RadioButton).let {
            it.text = label
            it.setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    selectedOption = value
                }
            }
        }
    }
}

typealias OnOptionChangedListener = (radioGroupLayout: RadioGroupLayout, value: Any?) -> Unit


fun optinArrayOptionAdapter(items: List<Pair<String, OptinValue>>) = ArrayOptionAdapter(items) { list, position ->
    if (position < list.size - 1) R.layout.account_radio_button else R.layout.account_radio_button_last
}

fun <T : Any> arrayOptionAdapter(items: List<Pair<String, OptinValue>>,
                                 layoutResId: Int) = ArrayOptionAdapter(items) { _, _ -> layoutResId }

interface OptionAdapter {

    val count: Int

    fun getItemLayoutResId(position: Int): Int
    fun getItemLabel(position: Int): String
    fun getItemValue(position: Int): Any

    fun unregisterDataSetObserver(observer: DataSetObserver)
    fun registerDataSetObserver(observer: DataSetObserver)
}

class EmptyAdapter : OptionAdapter {

    override val count = 0

    override fun getItemLayoutResId(position: Int): Int = throw IndexOutOfBoundsException()
    override fun getItemLabel(position: Int): String = throw IndexOutOfBoundsException()
    override fun getItemValue(position: Int): Any = throw IndexOutOfBoundsException()

    override fun unregisterDataSetObserver(observer: DataSetObserver) {}
    override fun registerDataSetObserver(observer: DataSetObserver) {}
}

class ArrayOptionAdapter<in T : Any>(private var items: List<Pair<String, T>>,
                                     private val layoutResId: (List<Pair<String, T>>, Int) -> Int) : OptionAdapter {

    private val observers = CopyOnWriteArrayList<DataSetObserver>()
    override val count = items.size

    fun setItems(items: List<Pair<String, T>>) {
        this.items = items
        observers.forEach { it.onChanged() }
    }

    override fun getItemLayoutResId(position: Int): Int = layoutResId(items, position)
    override fun getItemLabel(position: Int): String = items[position].first
    override fun getItemValue(position: Int): Any = items[position].second

    override fun registerDataSetObserver(observer: DataSetObserver) {
        if (!observers.contains(observer)) observers += observer
    }

    override fun unregisterDataSetObserver(observer: DataSetObserver) {
        observers -= observer
    }
}

fun OptionAdapter.isEmpty() = count == 0
val OptionAdapter.iterator: Iterator<Triple<Int, String, Any>>
    get() = if (isEmpty()) emptyList<Triple<Int, String, Any>>().iterator() else (0 until count).map { Triple(getItemLayoutResId(it), getItemLabel(it), getItemValue(it)) }.iterator()

fun OptionAdapter.getItemValuePosition(item: Any): Int? = if (isEmpty()) null else (0 until count).first { getItemValue(it) == item }
