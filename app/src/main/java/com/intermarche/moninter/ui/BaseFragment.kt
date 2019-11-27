package com.intermarche.moninter.ui

import androidx.fragment.app.Fragment
import com.intermarche.moninter.data.analytics.TagManager
import timber.log.Timber
import javax.inject.Inject

abstract class BaseFragment : Fragment() {

    @Inject lateinit var tagManager: TagManager

    override fun onResume() {
        super.onResume()
        sendScreenTag()
    }

    open fun sendScreenTag() {
        tagManager.tagScreenView(requireContext(), this.javaClass.simpleName)
        Timber.e("called tagScreenView ${this.javaClass.simpleName}")
    }
}