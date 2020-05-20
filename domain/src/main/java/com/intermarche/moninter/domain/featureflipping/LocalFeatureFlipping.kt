package com.intermarche.moninter.domain.featureflipping

import android.content.SharedPreferences
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CRITEO_FLAGSHIP_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.CURRENTLY_BENEFIT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DATA_DOME_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DATA_DOME_USER_AGENT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DIDOMI_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.EXCEPTIONAL_DATES_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.FID_ORDER_DATE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.GOOD_DEAL_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HELP_CENTER_V_2_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HOME_EDITO_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.HOME_HEADER_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.ITM_MIGRATION_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.JACKPOT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LAD_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LS_CARD_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.LUCKY_CART_GAME_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MARKET_PLACE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MAX_ORDER_REACHED_ONLINE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.MESSENGER_SAV_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NETWORK_ERROR_CODE_DISPLAY
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.NOTIFICATION_CENTER_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.QUEUE_IT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.RATING_POPUP_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TGTG_REMOTE_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TOO_GOOD_TO_GO_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.TWO_BENEFIT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.UNAVAILABLE_SLOT_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.UNIVERSES_IMAGES_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.ZOOM_IMAGE_PRODUCT_FEATURE_ID

object LocalFeatureFlipping : FeatureFlipping {


    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()

    fun init(sharedPreferences: SharedPreferences) {
        LocalFeatureFlipping.sharedPreferences = sharedPreferences
    }

    fun initAppFeaturesList(features: List<Feature>) {
        appFeatures = features
    }

    fun syncLocalFeatureFlipping(features: List<Feature>) {
        features.filter { it.isEnabled && !sharedPreferences.contains(it.featureId) }.forEach {
            sharedPreferences.edit().putBoolean(it.featureId, true).apply()
        }
    }

    fun resetFeatureFlippingSharedPref() {
        sharedPreferences.edit().clear().apply()
    }

    override fun updateFeature(featureId: String, isEnabled: Boolean) = sharedPreferences.edit().putBoolean(featureId, isEnabled).apply()

    override fun isFeatureActivated(featureId: String): Boolean = sharedPreferences.getBoolean(featureId, appFeatures.firstOrNull { it.featureId == featureId }?.isEnabled
            ?: false)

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
    fun isLadEnabled()= isFeatureActivated(LAD_FEATURE_ID)
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
