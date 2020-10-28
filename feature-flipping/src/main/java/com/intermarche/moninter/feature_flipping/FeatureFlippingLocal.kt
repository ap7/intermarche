package com.intermarche.moninter.feature_flipping

import android.content.SharedPreferences
import com.google.gson.Gson
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.i_annotation.FeatureFlippingSource
import com.intermarche.moninter.i_annotation.FeaturesData
import com.intermarche.moninter.feature_flipping.BuildConfig


@FeatureFlippingSource(source = "FeatureFlipping.json")
object FeatureFlippingLocal : FeatureFlipping {


    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()
    var defaultFeatures: List<Feature> = emptyList()
    var isTesting: Boolean = false

    fun init(sharedPreferences: SharedPreferences) {
        FeatureFlippingLocal.sharedPreferences = sharedPreferences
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
            map[FEATURE_FLIPPING_REMOTE_KEY]?.let {
                val defaultAppFeatures = Gson().fromJson(it, FeaturesData::class.java)
                defaultFeatures = defaultAppFeatures.features
            }
        }
        return defaultFeatures.firstOrNull { it.id == featureId }?.isEnabled

    }

    private fun syncSharedPreferences() {
        if (!BuildConfig.DEBUG || BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
            appFeatures.forEach {
                updateFeature(it.id, it.isEnabled)
            }
        }
    }

    override fun updateFeature(featureId: String, isEnabled: Boolean) = sharedPreferences.edit().putBoolean(featureId, isEnabled).apply()

    override fun isFeatureActivated(featureId: String): Boolean = sharedPreferences.getBoolean(featureId, appFeatures.firstOrNull { it.id == featureId }?.isEnabled
            ?: if (!isTesting) getDefaultFeatureValue(featureId) ?: false else false)
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
