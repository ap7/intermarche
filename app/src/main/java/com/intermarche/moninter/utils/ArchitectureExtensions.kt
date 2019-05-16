package com.intermarche.moninter.utils

import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.Observable
import androidx.databinding.PropertyChangeRegistry
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProviders

/**
 * Get a barCodeviewModel that is bound to the Activity's lifecycle (meaning that it will survive config changes).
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
 * Get a barCodeviewModel that is bound to the Fragment's lifecycle (meaning that it will survive config changes).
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
 * Get a barCodeviewModel that is bound to the Fragment's parent activity's lifecycle.
 * @param f the factory closure that will instantiate the ViewModel when it does not exist already.
 */
internal inline fun <reified T : ViewModel> Fragment.getActivityViewModel(crossinline f: () -> T): T {
    val parentActivity = this.requireActivity()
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
