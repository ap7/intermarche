package com.intermarche.moninter.tools.featureflipping

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.CRITEO_FLAGSHIP_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.DATA_DOME_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.DATA_DOME_USER_AGENT_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.DIDOMI_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.EXCEPTIONAL_DATES_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.FID_ORDER_DATE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.HOME_EDITO_REMOTE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.HOME_HEADER_REMOTE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.ITM_MIGRATION_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.JACKPOT_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.LS_CARD_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.LUCKY_CART_GAME_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.MARKET_PLACE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.MAX_ORDER_REACHED_ONLINE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.MESSENGER_SAV_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.NOTIFICATION_CENTER_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.QUEUE_IT_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.RATING_POPUP_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.TGTG_REMOTE_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.TOO_GOOD_TO_GO_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.UNAVAILABLE_SLOT_FEATURE_ID
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingIds.ZOOM_IMAGE_PRODUCT_FEATURE_ID

object LocalFeatureFlipping : FeatureFlipping {

    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<com.intermarche.moninter.domain.featureflipping.Feature> = emptyList()

    fun init(application: Application) {
        sharedPreferences = application.getSharedPreferences(FEATURE_FLIPPING_KEY, Context.MODE_PRIVATE)
    }

    fun initAppFeaturesList(features: List<com.intermarche.moninter.domain.featureflipping.Feature>) {
        appFeatures = features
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
    fun isExceptionalDatesEnabled() = isFeatureActivated(EXCEPTIONAL_DATES_ID)
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
