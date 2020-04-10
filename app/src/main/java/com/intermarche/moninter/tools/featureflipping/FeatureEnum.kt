package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.CRITEO_BUTTERFLY_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.CRITEO_FLAGSHIP_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.DATA_DOME_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.DATA_DOME_USER_AGENT_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.DIDOMI_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.FAVOURITE_PRODUCTS_LIST_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.FAVOURITE_PRODUCTS_LIST_SECOND_PART_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.FLASH_SALE_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.GOOGLE_ANALYTICS_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.HOME_EDITO_REMOTE_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.HOME_HEADER_REMOTE_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.ITM_MIGRATION_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.LS_CARD_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.LUCKY_CART_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.LUCKY_CART_GAME_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.MESSENGER_SAV_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.NOTIFICATION_CENTER_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.MAX_ORDER_REACHED_ONLINE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.RATING_POPUP_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.TGTG_REMOTE_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.TOO_GOOD_TO_GO_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.UNAVAILABLE_SLOT_DEFAULT_VALUE
import com.intermarche.moninter.tools.featureflipping.FeatureFlippingDefaultsValues.ZOOM_IMAGE_PRODUCT_DEFAULT_VALUE

/**
 * Enum which contains list of flippable features with their id in feature_flipping_menu
 */
enum class FeatureEnum(val featureId: Int, val isActivatedByDefault: Boolean = false) {
    SYNC_CART(R.id.feature_cart),
    AT_DEBUGGER(R.id.feature_at_debugger),
    OKHTTP_LOGS(R.id.feature_okhttp_logs, isActivatedByDefault = BuildConfig.OKHTTP_LOGS_DEFAULT),
    MARKET_PLACE(R.id.feature_market_place, isActivatedByDefault = FeatureFlippingDefaultsValues.MARKET_PLACE_DEFAULT_VALUE),
    HISTORIC_SEARCH(R.id.feature_search_historic, isActivatedByDefault = FeatureFlippingDefaultsValues.SEARCH_HISTORIC_DEFAULT_VALUE),
    SEARCH_WITH_SCAN(R.id.feature_search_with_scan, isActivatedByDefault = FeatureFlippingDefaultsValues.SEARCH_WITH_SCAN_DEFAULT_VALUE),
    PRODUCT_DETAILS_V3(R.id.feature_product_details_V2, isActivatedByDefault = FeatureFlippingDefaultsValues.PRODUCT_DETAILS_V3_DEFAULT_VALUE),
    DOUBLE_PANIER(R.id.feature_double_panier, isActivatedByDefault = FeatureFlippingDefaultsValues.DOUBLE_PANIER_DEFAULT_VALUE),
    CUSTOMISATION_HOME(R.id.feature_customisation_home, isActivatedByDefault = FeatureFlippingDefaultsValues.CUSTOMISATION_HOME_DEFAULT_VALUE),
    FID_ORDER_DATE(R.id.feature_fid_order_date, isActivatedByDefault = FeatureFlippingDefaultsValues.FID_ORDER_DATE),
    USUAL_PRODUCTS_UPADTE(R.id.usual_products_update, isActivatedByDefault = FeatureFlippingDefaultsValues.USUAL_PRODUCT_UPDATE),
    JACKPOT(R.id.feature_jackpot, isActivatedByDefault = FeatureFlippingDefaultsValues.JACKPOT_DEFAULT_VALUE),
    FAVOURITE_PRODUCTS_LIST(R.id.feature_favourite_products_list, isActivatedByDefault = FAVOURITE_PRODUCTS_LIST_DEFAULT_VALUE),
    FAVOURITE_PRODUCTS_LIST_SECOND_PART(R.id.feature_favourite_products_list_second_part, isActivatedByDefault = FAVOURITE_PRODUCTS_LIST_SECOND_PART_DEFAULT_VALUE),
    GOOGLE_ANALYTICS(R.id.feature_ga, isActivatedByDefault = GOOGLE_ANALYTICS_DEFAULT_VALUE),
    FLASH_SALE(R.id.feature_flash_sale, isActivatedByDefault = FLASH_SALE_DEFAULT_VALUE),
    LUCKY_CART(R.id.feature_lucky_cart, isActivatedByDefault = LUCKY_CART_DEFAULT_VALUE),
    LUCKY_CART_GAME(R.id.feature_lucky_cart_game, isActivatedByDefault = LUCKY_CART_GAME_DEFAULT_VALUE),
    DATA_DOME(R.id.feature_data_dome, isActivatedByDefault = DATA_DOME_DEFAULT_VALUE),
    TOO_GOOD_TO_GO(R.id.feature_too_good_to_go, isActivatedByDefault = TOO_GOOD_TO_GO_DEFAULT_VALUE),
    DIDOMI(R.id.feature_didomi, isActivatedByDefault = DIDOMI_DEFAULT_VALUE),
    DATA_DOME_USER_AGENT(R.id.feature_data_dome_user_agent, isActivatedByDefault = DATA_DOME_USER_AGENT_DEFAULT_VALUE),
    CRITEO_BUTTER_FLY(R.id.feature_criteo_butterfly, isActivatedByDefault = CRITEO_BUTTERFLY_DEFAULT_VALUE),
    CRITEO_FLAGSHIP(R.id.feature_criteo_flagShip, isActivatedByDefault = CRITEO_FLAGSHIP_DEFAULT_VALUE),
    LS_CARD(R.id.feature_ls_card, isActivatedByDefault = LS_CARD_DEFAULT_VALUE),
    ITM_CONNECT_MIGRATION(R.id.feature_itm_migration, isActivatedByDefault = ITM_MIGRATION_DEFAULT_VALUE),
    TGTG_REMOTE(R.id.feature_tgtg_remote, isActivatedByDefault = TGTG_REMOTE_DEFAULT_VALUE),
    HOME_EDITO_REMOTE(R.id.feature_home_edito, isActivatedByDefault = HOME_EDITO_REMOTE_DEFAULT_VALUE),
    HOME_HEADER_REMOTE(R.id.feature_home_header_remote, isActivatedByDefault = HOME_HEADER_REMOTE_DEFAULT_VALUE),
    NOTIFICATION_CENTER(R.id.feature_notification_center, isActivatedByDefault = NOTIFICATION_CENTER_DEFAULT_VALUE),
    RATING_POPUP(R.id.feature_rating_popup, RATING_POPUP_DEFAULT_VALUE),
    ZOOM_IMAGE_PRODUCT(R.id.feature_zoom_image_product, ZOOM_IMAGE_PRODUCT_DEFAULT_VALUE),
    MESSENGER_SAV(R.id.feature_messenger_sav, MESSENGER_SAV_DEFAULT_VALUE),
    UNAVAILABLE_SLOT(R.id.feature_unavailable_slot, isActivatedByDefault = UNAVAILABLE_SLOT_DEFAULT_VALUE),
    MAX_ONLINE_PAIMENT_REACHED(R.id.feature_max_order_online, MAX_ORDER_REACHED_ONLINE);


    companion object {
        private val map = FeatureEnum.values().associateBy(FeatureEnum::featureId)
        fun fromFeatureId(type: Int) = map[type]
    }

}
