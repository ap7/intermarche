package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.feedback.FeedbackType

interface LocalPreferences {
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
    fun hasAccessToStore(storeId: String): Boolean
    fun grantAccessToStore(storeId: String)
    fun answeredBetaQuestion(feedbackType: FeedbackType)
    fun hasAnsweredBetaQuestion(feedbackType: FeedbackType): Boolean
    fun saveTimeStartTunnel(startTime: Long)
    fun getTimeStartTunnel ():Long
    fun removeTimeStartTunnel ()
    fun saveHomeCustomisationPreferences()
    fun updateHomeCustomisationPreferences(key:String)
    fun getHomeCustomisationPreferences ()
    fun initHomeCustomisationPreferences()
}
