package com.intermarche.moninter.tools.featureflipping

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R

/**
 * Enum which contains list of flippable features with their id in feature_flipping_menu
 */
enum class FeatureEnum(val featureId: Int, val isActivatedByDefault: Boolean = false) {
    SYNC_CART(R.id.feature_cart),
    ITM_CONNECT(R.id.feature_itm_connect, isActivatedByDefault = true),
    AT_DEBUGGER(R.id.feature_at_debugger),
    ONLINE_PAYMENT(R.id.feature_online_payment, isActivatedByDefault = true),
    OKHTTP_LOGS(R.id.feature_okhttp_logs, isActivatedByDefault = BuildConfig.OKHTTP_LOGS_DEFAULT);


    companion object {
        private val map = FeatureEnum.values().associateBy(FeatureEnum::featureId)
        fun fromFeatureId(type: Int) = map[type]
    }
}
