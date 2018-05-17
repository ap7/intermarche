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

    private val onOptionChangeListeners = CopyOnWriteArrayList<(radioGroupLayout: RadioGroupLayout, value: Any?) -> Unit>()

    private val adapterObserver = object : DataSetObserver() {
        override fun onChanged() {
            super.onChanged()
            updateOptions()
        }
    }

    var selectedOption: Any? = null

    var adapter: OptionsAdapter<Option> = EmptyOptionsAdapter()
        set(value) {
            field.unregisterDataSetObserver(adapterObserver)
            field = value
            field.registerDataSetObserver(adapterObserver)
            updateOptions()
        }

    fun addOnOptionChangeListener(listener: (radioGroupLayout: RadioGroupLayout, value: Any?) -> Unit) {
        if (!onOptionChangeListeners.contains(listener)) onOptionChangeListeners += listener
    }

    fun removeOnOptionChangeListener(listener: (radioGroupLayout: RadioGroupLayout, value: Any?) -> Unit) {
        onOptionChangeListeners -= listener
    }

    private fun onOptionSelected(value: Any) {
        selectedOption = value
        onOptionChangeListeners.forEach { it.invoke(this@RadioGroupLayout, value) }
    }

    fun selectOption(value: Any?) {
        selectedOption = value
        value?.let {
            adapter.getItemValuePosition(it)?.let { position ->
                optionAt(position).isChecked = true
            } ?: throw IllegalArgumentException()
        } ?: clear()
    }

    private fun updateOptions() {
        removeAllViews()
        adapter.items.forEach { addOption(it.layoutResId, it.label, it.value) }
    }

    private fun addOption(layoutResId: Int, label: String, value: Any) {
        (addView(layoutResId) as RadioButton).let { option ->
            option.text = label
            option.setOnClickListener { if (option.isChecked) onOptionSelected(value) }
        }
    }

    data class Option(val label: String,
                      val value: Any,
                      val layoutResId: Int)
}

fun optInOptionsAdapter(items: List<Pair<String, OptinValue>>) = ArrayOptionsAdapter(items.mapIndexed { index, item ->
    RadioGroupLayout.Option(item.first,
                            item.second,
                            if (index < items.lastIndex) R.layout.account_radio_button else R.layout.account_radio_button_last)
})

fun OptionsAdapter<RadioGroupLayout.Option>.getItemValuePosition(value: Any): Int? = items.indexOfFirst { it.value == value }
