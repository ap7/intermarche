package com.intermarche.moninter.utils

import androidx.annotation.NonNull
import androidx.databinding.BaseObservable
import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import androidx.lifecycle.ViewModel
import kotlin.properties.ObservableProperty
import kotlin.reflect.KProperty

/**
 * ViewModel with ability to be dataBinded without using Observable* fields. Instead use [notifyChange] or
 * [notifyPropertyChanged] to tell the view that some data has to be refreshed on screen.
 * Simply extend this viewModel to obtain those capabilities.
 */
abstract class ObservableViewModel : ViewModel(), Observable {

    private val mCallbacks: PropertyChangeRegistry by lazy {
        PropertyChangeRegistry()
    }

    override fun addOnPropertyChangedCallback(
        @NonNull callback: Observable.OnPropertyChangedCallback,
    ) {
        mCallbacks.add(callback)
    }

    override fun removeOnPropertyChangedCallback(
        @NonNull callback: Observable.OnPropertyChangedCallback,
    ) {
        mCallbacks.remove(callback)
    }

    fun notifyChange() {
        mCallbacks.notifyCallbacks(this, 0, null)
    }

    fun notifyPropertyChanged(fieldId: Int) {
        mCallbacks.notifyCallbacks(this, fieldId, null)
    }
}

class BindableProperty<T>(
    initialValue: T,
    private val notifyPropertyChanged: (Int) -> Unit,
    private val propertyId: Int,
    private val onChange: ((T) -> Unit)? = null,
) : ObservableProperty<T>(initialValue) {

    override fun beforeChange(property: KProperty<*>, oldValue: T, newValue: T) =
        oldValue != newValue

    override fun afterChange(property: KProperty<*>, oldValue: T, newValue: T) {
        onChange?.invoke(newValue)
        notifyPropertyChanged(propertyId)
    }
}

fun <T> BaseObservable.bindable(initialValue: T, propertyId: Int, onChange: ((T) -> Unit)? = null) =
    BindableProperty(
        initialValue = initialValue,
        notifyPropertyChanged = this::notifyPropertyChanged,
        propertyId = propertyId,
        onChange = onChange,
    )

fun <T> ObservableViewModel.bindable(
    initialValue: T,
    propertyId: Int,
    onChange: ((T) -> Unit)? = null,
) = BindableProperty(
    initialValue = initialValue,
    notifyPropertyChanged = this::notifyPropertyChanged,
    propertyId = propertyId,
    onChange = onChange,
)
