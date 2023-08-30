package com.intermarche.moninter.ui

import android.graphics.Bitmap
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.utils.HighlightUtils
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

abstract class BaseFragment : Fragment() {

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var tagContext: TagContext
    lateinit var screenName: String
    open suspend fun setupScreenName(): String {
        return this.javaClass.simpleName
    }

    @Inject
    lateinit var highlightUtils: HighlightUtils
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            if (!::screenName.isInitialized) {
                screenName = setupScreenName()
            }
            sendScreenTag()
        }
    }

    open fun sendScreenTag() {
        if (::screenName.isInitialized) {
            tagManager.tagScreenView(screenName)
            Timber.e("called tagScreenView ${this.javaClass.simpleName}")
        }
    }

    fun openFormInFragment(formID: String, containerID: Int, screenShot: Bitmap? = null) {
        (activity as? BaseActivity)?.let { activity ->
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
