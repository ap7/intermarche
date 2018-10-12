package com.intermarche.moninter.utils

import android.arch.lifecycle.ViewModel
import android.databinding.BaseObservable
import android.databinding.Observable
import android.databinding.PropertyChangeRegistry
import kotlin.properties.ObservableProperty
import kotlin.reflect.KProperty

/**
 * Interface to allow delegation for observable viewModels
 */
interface NotifiableObservable : Observable {
    fun setDelegator(delegator: NotifiableObservable)
    fun notifyChange()
    fun notifyPropertyChanged(propertyId: Int)
}

/**
 * Implementation similar to [android.databinding.BaseObservable], with the capability to delegate with
 * Kotlin's delegation pattern.
 */
class BaseNotifiableObservable : NotifiableObservable {

    companion object {
        private const val ALL_PROPERTIES = 0
    }

    private val changeRegistryProperty = lazy { PropertyChangeRegistry() }
    private val changeRegistry: PropertyChangeRegistry by changeRegistryProperty
    private lateinit var delegator: NotifiableObservable

    override fun setDelegator(delegator: NotifiableObservable) {
        this.delegator = delegator
    }

    override fun addOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback) {
        changeRegistry.add(callback)
    }

    override fun removeOnPropertyChangedCallback(callback: Observable.OnPropertyChangedCallback) {
        changeRegistry.remove(callback)
    }

    override fun notifyChange() {
        if (changeRegistryProperty.isInitialized()) {
            changeRegistry.notifyCallbacks(delegator, ALL_PROPERTIES, null)
        }
    }

    override fun notifyPropertyChanged(propertyId: Int) {
        if (changeRegistryProperty.isInitialized()) {
            changeRegistry.notifyCallbacks(delegator, propertyId, null)
        }
    }
}

/**
 * ViewModel with ability to be dataBinded without using Observable* fields. Instead use [notifyChange] or
 * [notifyPropertyChanged] to tell the view that some data has to be refreshed on screen.
 * Simply extend this viewModel to obtain those capabilities.
 */
open class ObservableViewModel() : ViewModel(), NotifiableObservable by BaseNotifiableObservable() {

    init {
        setDelegator(this)
    }
}

class BindableProperty<T>(
        initialValue: T,
        private val observable: BaseObservable,
        private val propertyId: Int,
        private val onChange: ((T) -> Unit)? = null) : ObservableProperty<T>(initialValue) {

    override fun beforeChange(property: KProperty<*>, oldValue: T, newValue: T) = oldValue != newValue

    override fun afterChange(property: KProperty<*>, oldValue: T, newValue: T) {
        onChange?.invoke(newValue)
        observable.notifyPropertyChanged(propertyId)
    }
}

fun <T> BaseObservable.bindable(initialValue: T, propertyId: Int, onChange: ((T) -> Unit)? = null) = BindableProperty(
        initialValue = initialValue,
        observable = this,
        propertyId = propertyId,
        onChange = onChange
)