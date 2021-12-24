package com.intermarche.moninter.utils

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Get a viewModel that is bound to the Activity's lifecycle (meaning that it will survive config changes).
 * @param f the factory closure that will instantiate the ViewModel when it does not exist already.
 */
internal inline fun <reified T : ViewModel> AppCompatActivity.getViewModel(crossinline f: () -> T): T {
    return ViewModelProvider(this, factory(f)).get(T::class.java).also {
        if (it is LifecycleObserver) {
            lifecycle.addObserver(it)
        }
    }
}

internal inline fun <reified T : ViewModel> FragmentActivity.getViewModel(crossinline f: () -> T): T {
    return ViewModelProvider(this, factory(f)).get(T::class.java).also {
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
    return ViewModelProvider(this, factory(f)).get(T::class.java).also {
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
    val parentActivity = this.requireActivity()
    return ViewModelProvider(parentActivity, factory(f)).get(T::class.java).also {
        if (it is LifecycleObserver) {
            parentActivity.lifecycle.addObserver(it)
        }
    }
}

@Suppress("UNCHECKED_CAST")
internal inline fun <VM : ViewModel> factory(crossinline f: () -> VM) =
    object : ViewModelProvider.NewInstanceFactory() {
        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            return f() as T
        }
    }
