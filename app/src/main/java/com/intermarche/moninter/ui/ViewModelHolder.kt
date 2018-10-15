package com.intermarche.moninter.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction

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