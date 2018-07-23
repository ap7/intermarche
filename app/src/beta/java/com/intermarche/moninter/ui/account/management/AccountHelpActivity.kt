package com.intermarche.moninter.ui.account.management

import android.app.Activity
import com.intermarche.moninter.data.local.feedback.FeedbackType
import com.intermarche.moninter.ui.feedback.FeedbackActivity

/**
 * Mock activity for feedback that simply redirects to in-app feedback webview
 */
class AccountHelpActivity: Activity() {
    companion object {
        fun createIntent(source: Activity) = FeedbackActivity.createIntent(source, FeedbackType.BETA_TESTERS_CONTACT_US)
    }
}