package com.intermarche.moninter.ui

import androidx.fragment.app.Fragment
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.utils.HighlightUtils
import timber.log.Timber
import javax.inject.Inject

abstract class BaseFragment : Fragment() {

    @Inject lateinit var tagManager: TagManager
    @Inject lateinit var tagContext: TagContext
    @Inject lateinit var highlightUtils: HighlightUtils
    override fun onResume() {
        super.onResume()
        sendScreenTag()
    }

    open fun sendScreenTag() {
        tagManager.tagScreenView(requireContext(),this.javaClass.simpleName)
        Timber.e("called tagScreenView ${this.javaClass.simpleName}")
    }
}

