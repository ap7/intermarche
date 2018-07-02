package com.intermarche.moninter.utils

import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.ViewModel
import android.arch.lifecycle.ViewModelProvider
import android.arch.lifecycle.ViewModelProviders
import android.databinding.Observable
import android.databinding.PropertyChangeRegistry
import android.support.v4.app.Fragment
import android.support.v7.app.AppCompatActivity

/**
 * Get a viewModel that is bound to the Activity's lifecycle (meaning that it will survive config changes).
 * @param f the factory closure that will instantiate the ViewModel when it does not exist already.
 */
internal inline fun <reified T : ViewModel> AppCompatActivity.getViewModel(crossinline f: () -> T): T {
    return ViewModelProviders.of(this, factory(f)).get(T::class.java).also {
        if (it is LifecycleObserver) {
            lifecycle.addObserver(it)
        }
    }
}

/**
 * Get a viewModel that is bound to the Fragment's lifecycle (meaning that it will survive config changes).
 * @param f the factory closure that will instantiate the ViewModel when it does not exist already.
 */
internal inline fun <reified T : ViewModel> Fragment.getViewModel(crossinline f: () -> T): T {
    return ViewModelProviders.of(this, factory(f)).get(T::class.java).also {
        if (it is LifecycleObserver) {
            lifecycle.addObserver(it)
        }
    }
}
/**
 * Get a viewModel that is bound to the Fragment's parent activity's lifecycle.
 * @param f the factory closure that will instantiate the ViewModel when it does not exist already.
 */
internal inline fun <reified T : ViewModel> Fragment.getActivityViewModel(crossinline f: () -> T): T {
    val parentActivity = this.activity
    return ViewModelProviders.of(parentActivity, factory(f)).get(T::class.java).also {
        if (it is LifecycleObserver) {
            parentActivity.lifecycle.addObserver(it)
        }
    }
}


@Suppress("UNCHECKED_CAST")
internal inline fun <VM : ViewModel> factory(crossinline f: () -> VM) = object : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return f() as T
    }
}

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
open class ObservableViewModel(private val notifiableObservable: NotifiableObservable = BaseNotifiableObservable()) : ViewModel(), NotifiableObservable by notifiableObservable {

    init {
        notifiableObservable.setDelegator(notifiableObservable)
    }
}