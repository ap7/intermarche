package com.intermarche.moninter.ui

import androidx.fragment.app.Fragment
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.utils.HighlightUtils
import com.intermarche.moninter.utils.findView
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

    fun openFormInFragment(formID: String, containerID: Int) {
        (activity as? BaseActivity)?.let { activity ->
            val screenShot = activity.getScreenshotBitmapFromView(view)
            // Since the bottom sheet messes with EVERYTHING by being on top of EVERYTHING
            // We need to change the Usabilla fragment transaction by using the childFragmentManager and by using a different FrameLayout
            // (The usual one being under the BottomSheet, and hidden by the BS)
            // Once Usabilla has the tools to display correctly the fragment, we hide the toolbar (only view being above the BS, and so, visible during Usabilla Form)
            // We display back the toolbar once Usabilla is on error or completed
            activity.usabillaFragmentManager = childFragmentManager
            activity.containerUsabillaID = containerID
            activity.forceLoadUsabilla(formID, {
                activity.supportActionBar?.show()
            }, onFragmentDismissed = {
                activity.supportActionBar?.show()
            }, screenShot = screenShot)
            activity.supportActionBar?.hide()
        }
    }
}

