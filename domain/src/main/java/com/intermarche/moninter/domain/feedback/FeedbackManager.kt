package com.intermarche.moninter.domain.feedback

interface FeedbackManager {
    /**
     * Log in to the feedback manager (if not done already)
     */
    fun login(accountId: String)

    /**
     * Log out from the feedback manager.
     */
    fun logout()
}