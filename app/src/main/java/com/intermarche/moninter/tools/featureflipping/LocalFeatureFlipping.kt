package com.intermarche.moninter.tools.featureflipping

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.*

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
    fun isDataDomeEnabled()= isFeatureActivated(DATA_DOME)
    fun isDataDomeForced()= isFeatureActivated(DATA_DOME_USER_AGENT)
    fun isGoogleAnalyticsEnabled()= isFeatureActivated(GOOGLE_ANALYTICS)

}

private const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
