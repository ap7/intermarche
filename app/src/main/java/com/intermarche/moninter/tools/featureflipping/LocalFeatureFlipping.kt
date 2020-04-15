package com.intermarche.moninter.tools.featureflipping

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CRITEO_FLAGSHIP
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DATA_DOME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DATA_DOME_USER_AGENT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DIDOMI
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FID_ORDER_DATE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_EDITO_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_HEADER_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.ITM_CONNECT_MIGRATION
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.JACKPOT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.LS_CARD
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.LUCKY_CART_GAME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MESSENGER_SAV
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.NOTIFICATION_CENTER
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MAX_ONLINE_PAIMENT_REACHED
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.RATING_POPUP
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.TGTG_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.TOO_GOOD_TO_GO
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.UNAVAILABLE_SLOT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.ZOOM_IMAGE_PRODUCT

object LocalFeatureFlipping : FeatureFlipping {

    private lateinit var sharedPreferences: SharedPreferences

    fun init(application: Application) {
        sharedPreferences = application.getSharedPreferences(FEATURE_FLIPPING_KEY, Context.MODE_PRIVATE)
    }

    override fun updateFeature(feature: Feature) = saveFeatureInSharedPref(feature)

    override fun isFeatureActivated(feature: FeatureEnum): Boolean = sharedPreferences.getBoolean(feature.name, feature.isActivatedByDefault)

    private fun saveFeatureInSharedPref(feature: Feature) = sharedPreferences.edit().putBoolean(feature.feature.name, feature.isActivated).apply()
    fun isFidOrderDateEnabled() = isFeatureActivated(FID_ORDER_DATE)
    fun isJackpotEnabled() = isFeatureActivated(JACKPOT)
    fun isLuckyCartGameEnabled() = isFeatureActivated(LUCKY_CART_GAME)
    fun isTooGoodToGoEnabled() = isFeatureActivated(TOO_GOOD_TO_GO)
    fun isDidomiEnabled() = isFeatureActivated(DIDOMI)
    fun isDataDomeEnabled() = isFeatureActivated(DATA_DOME)
    fun isDataDomeForced() = isFeatureActivated(DATA_DOME_USER_AGENT)
    fun isFeatureCriteoFlagShipEnabled() = isFeatureActivated(CRITEO_FLAGSHIP)
    fun isFeatureLsCardEnabled() = isFeatureActivated(LS_CARD)
    fun isFeatureItmConnectMigrationEnabled() = isFeatureActivated(ITM_CONNECT_MIGRATION)
    fun isFeatureTgtgRemoteEnabled() = isFeatureActivated(TGTG_REMOTE)
    fun isFeatureHomeEditoEnabled() = isFeatureActivated(HOME_EDITO_REMOTE)
    fun isFeatureHomeHeaderRemoteEnabled() = isFeatureActivated(HOME_HEADER_REMOTE)
    fun isRatingPopupEnabled() = isFeatureActivated(RATING_POPUP)
    fun isFeatureUnavailableSlotEnabled() = isFeatureActivated(UNAVAILABLE_SLOT)
    fun isFeatureNotificationCenterEnabled() = isFeatureActivated(NOTIFICATION_CENTER)
    fun isImageProductZoomEnabled() = isFeatureActivated(ZOOM_IMAGE_PRODUCT)
    fun isMaxOnlinePaymentEnabled()= isFeatureActivated(MAX_ONLINE_PAIMENT_REACHED)
    fun isFeatureMessengerEnabled() = isFeatureActivated(MESSENGER_SAV)

}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
