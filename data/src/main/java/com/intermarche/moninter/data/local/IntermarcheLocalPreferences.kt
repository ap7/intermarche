package com.intermarche.moninter.data.local

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.home.HomeCustomisationItem

class IntermarcheLocalPreferences(private val preferencesStorage: PreferencesStorage) : LocalPreferences {


    companion object {
        private const val ONBOARDING_KEY = "should_display_onboarding"
        private const val USER_PRIVATE_STORES = "user_private_stores"
        private const val USER_BETA_QUESTIONS_ANSWERED = "user_beta_questions_answered"
        private const val START_TIME_TUNNEL = "start_time_tunnel"
        private const val IS_HOME_CUSTOMISATION_INIT = "is_home_customisation_init"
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
        HomeCustomisationItem.values().forEach {
            if (it.isEnabled) {
                preferencesStorage.save(it.keyLocal, 1)
            } else {
                preferencesStorage.remove(it.keyLocal)
            }
        }
    }

    override fun updateHomeCustomisationPreferences(key: String) {
        if (preferencesStorage.contains(key)) {
            HomeCustomisationItem.values().find {
                it.keyLocal == key
            }?.isEnabled = false
            preferencesStorage.remove(key)
        } else {
            preferencesStorage.save(key, 1)
        }
    }

    override fun getHomeCustomisationPreferences() {
        HomeCustomisationItem.values().forEach {
            it.isEnabled = preferencesStorage.contains(it.keyLocal)
        }
    }

    override fun initHomeCustomisationPreferences() {
        if (!preferencesStorage.contains(IS_HOME_CUSTOMISATION_INIT)) {
            HomeCustomisationItem.values().forEach {
                preferencesStorage.save(it.keyLocal, 1)
            }
        }
    }

}
