package com.intermarche.moninter.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.KeyHomeItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class IntermarcheLocalPreferences(
    private val preferencesStorage: PreferencesStorage,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) :
    LocalPreferences {

    companion object {
        private const val ONBOARDING_KEY = "should_display_onboarding"
        private const val LAST_APP_CODE_VERSION = "LAST_APP_CODE_VERSION"
        private const val SHOWN_ONBOARDINGS = "SHOWN_ONBOARDINGS"
        private const val USER_PRIVATE_STORES = "user_private_stores"
        private const val USER_BETA_QUESTIONS_ANSWERED = "user_beta_questions_answered"
        private const val START_TIME_TUNNEL = "start_time_tunnel"
        private const val VERSION_HOME_CUSTOMISATION_KEY = "is_home_customisation_init"
        private const val VERSION_HOME_CUSTOMISATION = 1
        private const val LS_CARD_ACTIVATION_DATE_KEY = "ls_card_activation_date_key"
        private const val DELIVERY_MESSAGE_ACCEPTED = "delivery_message_accepted"
        private const val USE_OWN_BAGS = "use_own_bags"
        const val LS_ATTACHMENT_DELAY = 1000 * 60 * 6 // 6 min
        private const val GAS_PRICES_ORDER = "gas_prices_order"
        private const val ITM_CACHE_KEY = "ITM_CACHE_KEY"
        private const val USER_SHELVES_DISPLAY_CHOICE = "USER_SHELVES_DISPLAY_CHOICE"
        private const val NUMBER_OF_TIME_SNACK_BAR_SUBSTITUTION_SHOWED =
            "number_of_time_snack_bar_substitution_showed"
        private const val REDO_ORDER_NEW_FEATURE_KEY = "REDO_ORDER_NEW_FEATURE_KEY"
        private const val SCAN_INNIT_FEEDBACK_DATE = "scan_innit_feedback_date"
        private const val SCAN_INNIT_FEEDBACK_NUMBER = "scan_innit_feedback_number"
        private const val ONLY_ITM_PRODUCT_KEY = "only_itm_product_key"
    }

    override fun shouldShowOnboarding(): Boolean {
        synchronized(this) {
            return preferencesStorage.get(ONBOARDING_KEY)?.toBoolean() ?: true
        }
    }

    override fun shouldShowOnboarding(shouldShow: Boolean) {
        synchronized(this) {
            preferencesStorage.save(ONBOARDING_KEY, shouldShow.toString())
        }
    }

    override fun getLastVersionCode(): String? {
        synchronized(this) {
            return preferencesStorage.get(LAST_APP_CODE_VERSION)
        }
    }

    override fun saveLastVersionCode(version: String) {
        synchronized(this) {
            preferencesStorage.save(LAST_APP_CODE_VERSION, version)
        }
    }

    override fun getShownOnboardings(): Set<String> {
        synchronized(this) {
            return preferencesStorage.getSet(SHOWN_ONBOARDINGS)
        }
    }

    override fun saveShownOnboarding(id: String) {
        synchronized(this) {
            preferencesStorage.addToSet(SHOWN_ONBOARDINGS, id)
        }
    }

    override fun deleteOnboardingUpdateData() {
        synchronized(this) {
            preferencesStorage.remove(LAST_APP_CODE_VERSION)
            preferencesStorage.remove(SHOWN_ONBOARDINGS)
        }
    }

    override fun hasAccessToStore(storeId: String): Boolean {
        synchronized(this) {
            return preferencesStorage.getSet(USER_PRIVATE_STORES).contains(storeId)
        }
    }

    override fun grantAccessToStore(storeId: String) {
        synchronized(this) {
            preferencesStorage.addToSet(USER_PRIVATE_STORES, storeId)
        }
    }

    override fun answeredBetaQuestion(feedbackType: FeedbackType) {
        synchronized(this) {
            preferencesStorage.addToSet(USER_BETA_QUESTIONS_ANSWERED, feedbackType.name)
        }
    }

    override fun hasAnsweredBetaQuestion(feedbackType: FeedbackType): Boolean {
        synchronized(this) {
            return preferencesStorage.getSet(USER_BETA_QUESTIONS_ANSWERED)
                .contains(feedbackType.name)
        }
    }

    override fun saveTimeStartTunnel(startTime: Long) {
        synchronized(this) {
            preferencesStorage.save(START_TIME_TUNNEL, startTime)
        }
    }

    override fun getTimeStartTunnel(): Long {
        synchronized(this) {
            return preferencesStorage.getLong(START_TIME_TUNNEL)
        }
    }

    override fun removeTimeStartTunnel() {
        synchronized(this) {
            preferencesStorage.remove(START_TIME_TUNNEL)
        }
    }

    override fun updateHomeCustomisationPreferences(key: KeyHomeItems) {
        if (preferencesStorage.contains(key.name)) {
            preferencesStorage.remove(key.name)
        } else {
            preferencesStorage.save(key.name, 1)
        }
    }

    override fun initHomeCustomisationPreferences() {
        val currentVersion = preferencesStorage.getLong(VERSION_HOME_CUSTOMISATION_KEY)
        if (currentVersion != VERSION_HOME_CUSTOMISATION.toLong()) {
            val newVersion = 1L
            HomeCustomisation.items.forEach {
                preferencesStorage.remove(it.name)
                preferencesStorage.save(it.name, 1)
            }
            preferencesStorage.save(VERSION_HOME_CUSTOMISATION_KEY, newVersion)
        }
    }

    override fun reorderHomeCustomisationreferences() {
        HomeCustomisation.items.forEach {
            preferencesStorage.remove(it.name)
        }
        preferencesStorage.save(VERSION_HOME_CUSTOMISATION_KEY, 0)
        initHomeCustomisationPreferences()
    }

    override fun rearrangeHomeCustomisationPreferences(keys: List<KeyHomeItems>) {
        keys.forEach {
            preferencesStorage.remove(it.name)
            preferencesStorage.save(it.name, 1)
        }
    }

    override fun requestLSCardUpdate() {
        synchronized(this) {
            preferencesStorage.save(LS_CARD_ACTIVATION_DATE_KEY, System.currentTimeMillis())
        }
    }

    override fun isLSUpdateRequested(): Boolean {
        synchronized(this) {
            return preferencesStorage.getLong(LS_CARD_ACTIVATION_DATE_KEY).let {
                (System.currentTimeMillis() - it) < LS_ATTACHMENT_DELAY
            }
        }
    }

    override fun removeLsUpdateRequest() {
        synchronized(this) {
            preferencesStorage.remove(LS_CARD_ACTIVATION_DATE_KEY)
        }
    }

    override fun isDeliveryMessageAccepted(): Boolean {
        synchronized(this) {
            return preferencesStorage.getBoolean(DELIVERY_MESSAGE_ACCEPTED, false)
        }
    }

    override fun setDeliveryMessageAccepted() {
        synchronized(this) {
            preferencesStorage.save(DELIVERY_MESSAGE_ACCEPTED, true)
        }
    }

    override fun isUseOwnBagsChoiceSaved(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(USE_OWN_BAGS)
        }
    }

    override fun isUseOwnBags(): Boolean {
        synchronized(this) {
            return preferencesStorage.getBoolean(USE_OWN_BAGS, false)
        }
    }

    override fun setUseOwnBags(useOwnBags: Boolean) {
        synchronized(this) {
            preferencesStorage.save(USE_OWN_BAGS, useOwnBags)
        }
    }

    override fun getGasPricesOrder(): List<GasPrice.Type> {
        synchronized(this) {
            val json = preferencesStorage.get(GAS_PRICES_ORDER)
            return try {
                Gson().fromJson(json, object : TypeToken<List<GasPrice.Type>>() {}.type)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    override fun setGasPricesOrder(order: List<GasPrice.Type>) {
        synchronized(this) {
            preferencesStorage.save(GAS_PRICES_ORDER, Gson().toJson(order))
        }
    }

    override fun useItmCache(): Boolean {
        synchronized(this) {
            return preferencesStorage.getBoolean(ITM_CACHE_KEY, false)
        }
    }

    override fun setUseItmCache(useCache: Boolean) {
        synchronized(this) {
            preferencesStorage.save(ITM_CACHE_KEY, useCache)
        }
    }

    override fun resetUserChoices() {
        synchronized(this) {
            preferencesStorage.remove(GAS_PRICES_ORDER)
            preferencesStorage.remove(USE_OWN_BAGS)
            preferencesStorage.remove(NUMBER_OF_TIME_SNACK_BAR_SUBSTITUTION_SHOWED)
            HomeCustomisation.items.forEach {
                preferencesStorage.remove(it.name)
            }
        }
    }

    override fun isGridDisplayChosen(): Boolean {
        synchronized(this) {
            return preferencesStorage.getBoolean(USER_SHELVES_DISPLAY_CHOICE, true)
        }
    }

    override fun setShelvesDisplayChoice(isGrid: Boolean) {
        synchronized(this) {
            preferencesStorage.save(USER_SHELVES_DISPLAY_CHOICE, isGrid)
        }
    }

    override fun updateNumberOfShowSubstutionAlertUser() {
        synchronized(this) {
            val lastNumber =
                preferencesStorage.getLong(NUMBER_OF_TIME_SNACK_BAR_SUBSTITUTION_SHOWED)
            preferencesStorage.save(NUMBER_OF_TIME_SNACK_BAR_SUBSTITUTION_SHOWED, lastNumber + 1)
        }
    }

    override fun getNumberOfShowSubstutionAlertUser(): Long {
        synchronized(this) {
            return preferencesStorage.getLong(NUMBER_OF_TIME_SNACK_BAR_SUBSTITUTION_SHOWED)
        }
    }

    override fun isRedoOrderNewFeatureVisible(): Boolean {
        synchronized(this) {
            val isVisible = preferencesStorage.getBoolean(REDO_ORDER_NEW_FEATURE_KEY, true)
            if (isVisible) {
                preferencesStorage.save(REDO_ORDER_NEW_FEATURE_KEY, false)
            }
            return isVisible
        }
    }

    override fun storeInnitFeedbackLatestDisplayDate(date: Long) {
        preferencesStorage.save(SCAN_INNIT_FEEDBACK_DATE, date)
    }

    override fun getInnitFeedbackLatestDisplayDate(): Long {
        return preferencesStorage.getLong(SCAN_INNIT_FEEDBACK_DATE)
    }

    override fun increaseInnitFeedbackScanNumber() {
        preferencesStorage.save(
            SCAN_INNIT_FEEDBACK_NUMBER,
            (getInnitFeedbackScanNumber() + 1).toLong()
        )
    }

    override fun getInnitFeedbackScanNumber(): Int {
        return preferencesStorage.getLong(SCAN_INNIT_FEEDBACK_NUMBER).toInt()
    }

    override fun clearInnitFeedbackScanNumber() {
        preferencesStorage.remove(SCAN_INNIT_FEEDBACK_NUMBER)
    }

    override fun getOnlyItmProductOptin(): Boolean {
        return preferencesStorage.getBoolean(ONLY_ITM_PRODUCT_KEY, false)
    }

    override fun saveOnlyItmProductOptin(optin: Boolean) {
        preferencesStorage.save(ONLY_ITM_PRODUCT_KEY, optin)
    }
}
