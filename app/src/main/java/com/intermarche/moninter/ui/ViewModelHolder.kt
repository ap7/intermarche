package com.intermarche.moninter.ui

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentActivity
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentTransaction

class ViewModelHolder<T> : Fragment() {

    private var viewModel: T? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        retainInstance = true
    }

    companion object {
        fun <VIEWMODEL> from(activity: FragmentActivity, viewModelFactory: () -> VIEWMODEL): VIEWMODEL {
            val fragmentManager = activity.supportFragmentManager
            val activityTag = "${activity.javaClass.canonicalName}ViewModel"

            var viewModelHolder = fragmentManager.findFragmentByTag(activityTag) as? ViewModelHolder<VIEWMODEL>

            if (viewModelHolder == null) {
                viewModelHolder = ViewModelHolder<VIEWMODEL>().apply { this.viewModel = viewModelFactory() }
                fragmentManager.doInTransaction { add(viewModelHolder, activityTag) }
            } else if (viewModelHolder.viewModel == null) {
                viewModelHolder.viewModel = viewModelFactory()
            }

            return viewModelHolder.viewModel!!
        }
    }
}

inline fun FragmentManager.doInTransaction(body: FragmentTransaction.() -> Unit) {
    val transaction = beginTransaction()
    transaction.body()
    transaction.commit()
}