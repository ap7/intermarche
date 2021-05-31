package com.intermarche.moninter.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type
import com.intermarche.moninter.domain.home.HomeCustomisation
import com.intermarche.moninter.domain.home.KeyHomeItems

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage) : LocalPreferences {

    companion object {
        private const val ONBOARDING_KEY = "should_display_onboarding"
        private const val LAST_APP_CODE_VERSION = "LAST_APP_CODE_VERSION"
        private const val USER_PRIVATE_STORES = "user_private_stores"
        private const val USER_BETA_QUESTIONS_ANSWERED = "user_beta_questions_answered"
        private const val START_TIME_TUNNEL = "start_time_tunnel"
        private const val VERSION_HOME_CUSTOMISATION_KEY = "is_home_customisation_init"
        private const val VERSION_HOME_CUSTOMISATION = 1
        private const val LS_CARD_ACTIVATION_DATE_KEY = "ls_card_activation_date_key"
        private const val DELIVERY_MESSAGE_ACCEPTED = "delivery_message_accepted"
        private const val HIDE_BAG_MANAGEMENT_BANNER_KEY = "HIDE_BAG_MANAGEMENT_BANNER_KEY"
        private const val HIDE_BAG_MANAGEMENT_BANNER_COUNTER_KEY = "HIDE_BAG_MANAGEMENT_BANNER_COUNTER_KEY"
        const val LS_ATTACHMENT_DELAY = 1000 * 60 * 6 // 6 min
        private const val GAS_PRICES_ORDER = "gas_prices_order"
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

    override fun saveLastVersionCode(version : String) {
        synchronized(this) {
            preferencesStorage.save(LAST_APP_CODE_VERSION, version)
        }
    }

    override fun deleteVersionCode() {
        synchronized(this) {
            preferencesStorage.remove(LAST_APP_CODE_VERSION)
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
            return preferencesStorage.getSet(USER_BETA_QUESTIONS_ANSWERED).contains(feedbackType.name)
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

    override fun saveHomeCustomisationPreferences() {
        HomeCustomisation.items.forEach {
            if (it.isEnabled) {
                preferencesStorage.save(it.keyLocal.name, 1)
            } else {
                preferencesStorage.remove(it.keyLocal.name)
            }
        }
    }


    override fun updateHomeCustomisationPreferences(key: KeyHomeItems) {
        if (preferencesStorage.contains(key.name)) {
            preferencesStorage.remove(key.name)
        } else {
            preferencesStorage.save(key.name, 1)
        }

    }

    override fun getHomeCustomisationPreferences() {
        HomeCustomisation.items.forEach {
            it.isEnabled = preferencesStorage.contains(it.keyLocal.name)
        }
    }

    override fun initHomeCustomisationPreferences() {
        val currentVersion = preferencesStorage.getLong(VERSION_HOME_CUSTOMISATION_KEY)
        if (currentVersion != VERSION_HOME_CUSTOMISATION.toLong()) {
            val newVersion = 1L
            HomeCustomisation.items.forEach {
                preferencesStorage.remove(it.keyLocal.name)
                preferencesStorage.save(it.keyLocal.name, 1)
            }
            preferencesStorage.save(VERSION_HOME_CUSTOMISATION_KEY, newVersion)
        }
    }

    override fun reorderHomeCustomisationreferences() {
        HomeCustomisation.items.forEach {
            preferencesStorage.remove(it.keyLocal.name)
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

    override fun isNewFeatureBannerHidden(): Boolean {
        synchronized(this) {
            val isBannerHidden = preferencesStorage.getBoolean(HIDE_BAG_MANAGEMENT_BANNER_KEY)
            return if (isBannerHidden) true else {
                val currentViewCounter = preferencesStorage.getLong(HIDE_BAG_MANAGEMENT_BANNER_COUNTER_KEY)
                if (currentViewCounter >= 3) {
                    preferencesStorage.save(HIDE_BAG_MANAGEMENT_BANNER_KEY, true)
                    true
                } else {
                    val newCounter = currentViewCounter + 1
                    preferencesStorage.save(HIDE_BAG_MANAGEMENT_BANNER_COUNTER_KEY, newCounter)
                    false
                }
            }
        }
    }

    override fun hideBagManagementNewFeatureBanner(doHideBanner : Boolean) {
        synchronized(this) {
            preferencesStorage.save(HIDE_BAG_MANAGEMENT_BANNER_KEY, doHideBanner)
        }
    }

    override fun resetNewFeatureBanner() {
        synchronized(this) {
            preferencesStorage.remove(HIDE_BAG_MANAGEMENT_BANNER_KEY)
            preferencesStorage.remove(HIDE_BAG_MANAGEMENT_BANNER_COUNTER_KEY)

        }
    }

    override fun getGasPricesOrder(): List<GasPrice.Type> {
        synchronized(this) {
            val json = preferencesStorage.get(GAS_PRICES_ORDER)
            return try {
                Gson().fromJson(json, object : TypeToken<List<Type>>() {}.type)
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

}
