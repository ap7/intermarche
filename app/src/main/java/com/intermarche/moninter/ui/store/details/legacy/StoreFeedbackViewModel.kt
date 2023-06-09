package com.intermarche.moninter.ui.store.details.legacy

import android.view.View

/**
 * View Model describing a store service
 */
class StoreFeedbackViewModel(private val onFeedbackClickListener: () -> Unit?) {
    fun onFeedbackClick(view: View) {
        onFeedbackClickListener()
    }
}
