package com.intermarche.moninter.data.feedback

import com.intermarche.moninter.domain.feedback.FeedbackManager

class NoOpsFeedbackManager : FeedbackManager {

    override fun login(accountId: String) {
        // Do nothing
    }

    override fun logout() {
        // Do nothing
    }
}