package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.home.KeyHomeItems

interface LocalPreferences {
    fun hasAccessToStore(storeId: String): Boolean
    fun grantAccessToStore(storeId: String)
    fun answeredBetaQuestion(feedbackType: FeedbackType)
    fun hasAnsweredBetaQuestion(feedbackType: FeedbackType): Boolean
    fun saveTimeStartTunnel(startTime: Long)
    fun getTimeStartTunnel(): Long
    fun removeTimeStartTunnel()
    fun updateHomeCustomisationPreferences(key: KeyHomeItems)
    fun initHomeCustomisationPreferences()
    fun reorderHomeCustomisationreferences()
    fun rearrangeHomeCustomisationPreferences(keys: List<KeyHomeItems>)

    fun requestLSCardUpdate()
    fun isLSUpdateRequested(): Boolean
    fun removeLsUpdateRequest()

    fun isDeliveryMessageAccepted(): Boolean
    fun setDeliveryMessageAccepted()

    // Onboarding
    fun shouldShowOnboarding(): Boolean
    fun shouldShowOnboarding(shouldShow: Boolean)
    fun getLastVersionCode(): String?
    fun saveLastVersionCode(version: String)
    fun getShownOnboardings(): Set<String>
    fun saveShownOnboarding(id: String)

    // BagMangement Feature
    fun isUseOwnBagsChoiceSaved(): Boolean
    fun isUseOwnBags(): Boolean
    fun setUseOwnBags(useOwnBags: Boolean)

    // Gas display feature
    fun getGasPricesOrder(): List<GasPrice.Type>
    fun setGasPricesOrder(order: List<GasPrice.Type>)

    // used for debug Testing
    fun deleteOnboardingUpdateData()
    fun resetUserChoices()

    // ITM cache
    fun useItmCache(): Boolean
    fun setUseItmCache(useCache: Boolean)

    // shelves display choice
    fun isGridDisplayChosen(): Boolean
    fun setShelvesDisplayChoice(isGrid: Boolean)

    fun updateNumberOfShowSubstutionAlertUser()
    fun getNumberOfShowSubstutionAlertUser(): Long

    // Redo Order new Feature
    fun isRedoOrderNewFeatureVisible(): Boolean

    // Scan Innit Usabilla feedback
    fun storeInnitFeedbackLatestDisplayDate(date: Long)
    fun getInnitFeedbackLatestDisplayDate(): Long
    fun increaseInnitFeedbackScanNumber()
    fun getInnitFeedbackScanNumber(): Int
    fun clearInnitFeedbackScanNumber()

    fun getOnlyItmProductOptin(): Boolean
    fun saveOnlyItmProductOptin(optin: Boolean)
}
