package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.home.KeyHomeItems

interface LocalPreferences {
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
    fun shouldShowUpdateOnboarding(): Boolean
    fun shouldShowUpdateOnboarding(shouldShow: Boolean)
    fun hasAccessToStore(storeId: String): Boolean
    fun grantAccessToStore(storeId: String)
    fun answeredBetaQuestion(feedbackType: FeedbackType)
    fun hasAnsweredBetaQuestion(feedbackType: FeedbackType): Boolean
    fun saveTimeStartTunnel(startTime: Long)
    fun getTimeStartTunnel(): Long
    fun removeTimeStartTunnel()
    fun saveHomeCustomisationPreferences()
    fun updateHomeCustomisationPreferences(key: KeyHomeItems)
    fun getHomeCustomisationPreferences()
    fun initHomeCustomisationPreferences()
    fun reorderHomeCustomisationreferences()
    fun rearrangeHomeCustomisationPreferences(keys:List<KeyHomeItems>)

    fun requestLSCardUpdate()
    fun isLSUpdateRequested(): Boolean
    fun removeLsUpdateRequest()

    fun isDeliveryMessageAccepted() : Boolean
    fun setDeliveryMessageAccepted()
}
