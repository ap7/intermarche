package com.intermarche.moninter.tools.featureflipping

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CRITEO_BUTTER_FLY
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CRITEO_FLAGSHIP
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.CUSTOMISATION_HOME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DATA_DOME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DATA_DOME_USER_AGENT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DIDOMI
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.DOUBLE_PANIER
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FAVOURITE_PRODUCTS_LIST
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FAVOURITE_PRODUCTS_LIST_SECOND_PART
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FID_ORDER_DATE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.FLASH_SALE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.GOOGLE_ANALYTICS
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_EDITO_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_HEADER_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.ITM_CONNECT_MIGRATION
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.JACKPOT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.LS_CARD
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.LUCKY_CART
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.LUCKY_CART_GAME
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MESSENGER_SAV
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.NOTIFICATION_CENTER
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.PRODUCT_DETAILS_V3
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.MAX_ONLINE_PAIMENT_REACHED
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.RATING_POPUP
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.TGTG_REMOTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.TOO_GOOD_TO_GO
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.UNAVAILABLE_SLOT
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.USUAL_PRODUCTS_UPADTE
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.ZOOM_IMAGE_PRODUCT

object LocalFeatureFlipping : FeatureFlipping {

    private lateinit var sharedPreferences: SharedPreferences

    fun init(application: Application) {
        sharedPreferences = application.getSharedPreferences(FEATURE_FLIPPING_KEY, Context.MODE_PRIVATE)
    }

    override fun updateFeature(feature: Feature) = saveFeatureInSharedPref(feature)

    override fun isFeatureActivated(feature: FeatureEnum): Boolean = sharedPreferences.getBoolean(feature.name, feature.isActivatedByDefault)

    private fun saveFeatureInSharedPref(feature: Feature) = sharedPreferences.edit().putBoolean(feature.feature.name, feature.isActivated).apply()
    fun isProductDetailsV3Enabled() = isFeatureActivated(PRODUCT_DETAILS_V3)
    fun isDoublePanierActivated() = isFeatureActivated(DOUBLE_PANIER)
    fun isCustomisationHomeEnabled() = isFeatureActivated(CUSTOMISATION_HOME)
    fun isFidOrderDateEnabled() = isFeatureActivated(FID_ORDER_DATE)
    fun isJackpotEnabled() = isFeatureActivated(JACKPOT)
    fun isUsualProductsUpdateEnabled() = isFeatureActivated(USUAL_PRODUCTS_UPADTE)
    fun isFavouriteProductsListEnabled() = isFeatureActivated(FAVOURITE_PRODUCTS_LIST)
    fun isFavouriteProductsListSecondPartEnabled() = isFeatureActivated(FAVOURITE_PRODUCTS_LIST_SECOND_PART)
    fun isGoogleAnalyticsEnabled() = isFeatureActivated(GOOGLE_ANALYTICS)
    fun isFlashSaleEnabled() = isFeatureActivated(FLASH_SALE)
    fun isLuckyCartEnabled() = isFeatureActivated(LUCKY_CART)
    fun isLuckyCartGameEnabled() = isFeatureActivated(LUCKY_CART_GAME)
    fun isTooGoodToGoEnabled() = isFeatureActivated(TOO_GOOD_TO_GO)
    fun isDidomiEnabled() = isFeatureActivated(DIDOMI)
    fun isDataDomeEnabled() = isFeatureActivated(DATA_DOME)
    fun isDataDomeForced() = isFeatureActivated(DATA_DOME_USER_AGENT)
    fun isFeatureCriteoButterFlyEnabled() = isFeatureActivated(CRITEO_BUTTER_FLY)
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
