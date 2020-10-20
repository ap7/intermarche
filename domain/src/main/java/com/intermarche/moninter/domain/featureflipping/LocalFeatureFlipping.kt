package com.intermarche.moninter.domain.featureflipping

import android.content.SharedPreferences
import com.google.gson.Gson
import com.intermarche.moninter.domain.BuildConfig
import com.intermarche.moninter.domain.DEBUG_DEFAULT_VALUES
import com.intermarche.moninter.domain.FEATURE_FLIPPING_REMOTE_KEY
import com.intermarche.moninter.domain.RELEASE_DEFAULT_VALUES
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.APP_VERSION_STATUS_CHECK_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CACOM_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CONSENT_MANAGEMENT_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CRITEO_FLAGSHIP_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CURRENTLY_BENEFIT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DATA_DOME_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DATA_DOME_USER_AGENT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DIDOMI_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DISPLAY_WORDING_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.EXCEPTIONAL_DATES_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.FAQ_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.FEATURE_DISCOVERY_SMART_CONSO
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.FID_ORDER_DATE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.GOOD_DEAL_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HELP_CENTER_V_2_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HOME_EDITO_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HOME_HEADER_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.ITM_MIGRATION_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.JACKPOT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LAD_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LOT_PICNIC_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LS_CARD_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LUCKY_CART_GAME_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MARKET_PLACE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MAX_ORDER_REACHED_ONLINE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MAX_VOLUME_ERROR_MANAGEMENT_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MESSENGER_SAV_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NETWORK_ERROR_CODE_DISPLAY
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NOMADISM_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NOTIFICATION_CENTER_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.PAYLINE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.PDV_MESSAGE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.PEL_MEANS_OF_PAYMENT_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.QUEUE_IT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.RATING_POPUP_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SCAN_WITH_LIGHT_AND_BELL_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SCORE_INNIT_CUSTOM
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SCORE_INNIT_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SMARTCONSO_QUESTIONNAIRE_50PERCENT
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SMARTCONSO_QUESTIONNAIRE_BETA
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SMARTCONSO_QUESTIONNAIRE_FILTER_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.SMARTCONSO_QUESTIONNAIRE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TGTG_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TOO_GOOD_TO_GO_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TWO_BENEFIT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.UNAVAILABLE_SLOT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.UNIVERSES_IMAGES_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.USABILLA_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.WEIGHT_UNITS_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.ZOOM_IMAGE_PRODUCT_FEATURE_ID

object LocalFeatureFlipping : FeatureFlipping {


    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()
    var defaultFeatures: List<Feature> = emptyList()
    var isTesting: Boolean = false

    fun init(sharedPreferences: SharedPreferences) {
        LocalFeatureFlipping.sharedPreferences = sharedPreferences
        if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
            resetFeatureFlippingSharedPref()
        }
    }

    fun initAppFeaturesList(features: List<Feature>) {
        appFeatures = features
        syncSharedPreferences()
    }

    fun resetFeatureFlippingSharedPref() {
        sharedPreferences.edit().clear().apply()
    }


    private fun getDefaultFeatureValue(featureId: String): Boolean? {
        if (defaultFeatures.isEmpty()) {
            val map = if (BuildConfig.DEBUG) DEBUG_DEFAULT_VALUES else RELEASE_DEFAULT_VALUES
            map.get(FEATURE_FLIPPING_REMOTE_KEY)?.let {
                val defautlAppFeatures = Gson().fromJson(it, AppFeatures::class.java)
                defaultFeatures = defautlAppFeatures.featureList
            }
        }
        return defaultFeatures.firstOrNull { it.featureId == featureId }?.isEnabled

    }

    private fun syncSharedPreferences() {
        if (!BuildConfig.DEBUG || BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
            appFeatures.forEach {
                updateFeature(it.featureId, it.isEnabled)
            }
        }
    }

    override fun updateFeature(featureId: String, isEnabled: Boolean) = sharedPreferences.edit().putBoolean(featureId, isEnabled).apply()

    override fun isFeatureActivated(featureId: String): Boolean = sharedPreferences.getBoolean(featureId, appFeatures.firstOrNull { it.featureId == featureId }?.isEnabled
            ?: if (!isTesting) getDefaultFeatureValue(featureId) ?: false else false)

    fun isMarketPlaceEnabled() = isFeatureActivated(MARKET_PLACE_FEATURE_ID)
    fun isFidOrderDateEnabled() = isFeatureActivated(FID_ORDER_DATE_FEATURE_ID)
    fun isJackpotEnabled() = isFeatureActivated(JACKPOT_FEATURE_ID)
    fun isLuckyCartGameEnabled() = isFeatureActivated(LUCKY_CART_GAME_FEATURE_ID)
    fun isTooGoodToGoEnabled() = isFeatureActivated(TOO_GOOD_TO_GO_FEATURE_ID)
    fun isDidomiEnabled() = isFeatureActivated(DIDOMI_FEATURE_ID)
    fun isDataDomeEnabled() = isFeatureActivated(DATA_DOME_FEATURE_ID)
    fun isDataDomeForced() = isFeatureActivated(DATA_DOME_USER_AGENT_FEATURE_ID)
    fun isFeatureCriteoFlagShipEnabled() = isFeatureActivated(CRITEO_FLAGSHIP_FEATURE_ID)
    fun isFeatureLsCardEnabled() = isFeatureActivated(LS_CARD_FEATURE_ID)
    fun isFeatureItmConnectMigrationEnabled() = isFeatureActivated(ITM_MIGRATION_FEATURE_ID)
    fun isFeatureTgtgRemoteEnabled() = isFeatureActivated(TGTG_REMOTE_FEATURE_ID)
    fun isFeatureHomeEditoEnabled() = isFeatureActivated(HOME_EDITO_REMOTE_FEATURE_ID)
    fun isFeatureHomeHeaderRemoteEnabled() = isFeatureActivated(HOME_HEADER_REMOTE_FEATURE_ID)
    fun isRatingPopupEnabled() = isFeatureActivated(RATING_POPUP_FEATURE_ID)
    fun isFeatureUnavailableSlotEnabled() = isFeatureActivated(UNAVAILABLE_SLOT_FEATURE_ID)
    fun isFeatureNotificationCenterEnabled() = isFeatureActivated(NOTIFICATION_CENTER_FEATURE_ID)
    fun isImageProductZoomEnabled() = isFeatureActivated(ZOOM_IMAGE_PRODUCT_FEATURE_ID)
    fun isMaxOnlinePaymentEnabled() = isFeatureActivated(MAX_ORDER_REACHED_ONLINE_FEATURE_ID)
    fun isFeatureMessengerEnabled() = isFeatureActivated(MESSENGER_SAV_FEATURE_ID)
    fun isQueueItEnabled() = isFeatureActivated(QUEUE_IT_FEATURE_ID)
    fun isCurrentlyBenefitEnabled() = isFeatureActivated(CURRENTLY_BENEFIT_FEATURE_ID)
    fun isGoodDealBenefitEnabled() = isFeatureActivated(GOOD_DEAL_FEATURE_ID)
    fun isExceptionalDatesEnabled() = isFeatureActivated(EXCEPTIONAL_DATES_ID)
    fun isTwoBenefitsEnabled() = isFeatureActivated(TWO_BENEFIT_FEATURE_ID)
    fun isUniversesImagesEnabled() = isFeatureActivated(UNIVERSES_IMAGES_FEATURE_ID)
    fun isNetworkErrorCodeDisplayEnabled() = isFeatureActivated(NETWORK_ERROR_CODE_DISPLAY)
    fun isHelpCenterV2Enabled() = isFeatureActivated(HELP_CENTER_V_2_FEATURE_ID)
    fun isLadEnabled() = isFeatureActivated(LAD_FEATURE_ID)
    fun isDisplayWordingIdEnabled() = isFeatureActivated(DISPLAY_WORDING_FEATURE_ID)
    fun isNomadismEnabled() = isFeatureActivated(NOMADISM_ID)
    fun isFeatureLotPicnicEnabled() = isFeatureActivated(LOT_PICNIC_FEATURE_ID)
    fun isFeaturePDVMessageEnabled() = isFeatureActivated(PDV_MESSAGE_FEATURE_ID)
    fun isScoreInitEnabled() = isFeatureActivated(SCORE_INNIT_ID)
    fun isConsentManagementEnabled() = isFeatureActivated(CONSENT_MANAGEMENT_ID)
    fun isScanWithLightAndBellEnabled() = isFeatureActivated(SCAN_WITH_LIGHT_AND_BELL_ID)
    fun isWeightUnitsEnabled() = isFeatureActivated(WEIGHT_UNITS_ID)
    fun isFeatureDiscoverySmartConso() = isFeatureActivated(FEATURE_DISCOVERY_SMART_CONSO)
    fun isFeatureMaxVolumeEnabled() = isFeatureActivated(MAX_VOLUME_ERROR_MANAGEMENT_ID)
    fun isFeaturePELMeansOfPaymentEnabled() = isFeatureActivated(PEL_MEANS_OF_PAYMENT_ID)
    fun isAppVersionStatusCheckEnabled() = isFeatureActivated(APP_VERSION_STATUS_CHECK_ID)
    fun isFaqEnabled() = isFeatureActivated(FAQ_ID)
    fun isSmartConsoQuestionnaireEnabled() = isFeatureActivated(SMARTCONSO_QUESTIONNAIRE_ID)
    fun isSmartConsoQuestionnaireFilterEnabled() = isFeatureActivated(SMARTCONSO_QUESTIONNAIRE_FILTER_ID)
    fun isSmartConsoQuestionnaireBetaEnabled() = isFeatureActivated(SMARTCONSO_QUESTIONNAIRE_BETA)
    fun isSmartConsoQuestionnaire50PercentEnabled() = isFeatureActivated(SMARTCONSO_QUESTIONNAIRE_50PERCENT)
    fun isUsabillaEnabled() = isFeatureActivated(USABILLA_ID)
    fun isPaylineEnabled() = isFeatureActivated(PAYLINE_ID)
    fun isScoreInnitCustomEnabled() = isFeatureActivated(SCORE_INNIT_CUSTOM)
    fun isCacomEnabled() = isFeatureActivated(CACOM_ID)
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
