package com.intermarche.moninter.ui.utils

import androidx.fragment.app.FragmentActivity

interface TitledFragment {
    val title: String
}

fun FragmentActivity.bindTitleToFragment(fragmentContainerId: Int) {
    applyCurrentFragmentTitle(fragmentContainerId)
    supportFragmentManager.addOnBackStackChangedListener {
        applyCurrentFragmentTitle(fragmentContainerId)
    }
}

private fun FragmentActivity.applyCurrentFragmentTitle(fragmentContainerId: Int) {
    (supportFragmentManager.findFragmentById(fragmentContainerId) as? TitledFragment)?.also {
        this.title = it.title
    }
}
