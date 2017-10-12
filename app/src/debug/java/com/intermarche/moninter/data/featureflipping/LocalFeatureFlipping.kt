package com.intermarche.moninter.data.featureflipping

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import java.util.*

object  LocalFeatureFlipping : FeatureFlipping {

    private val features = mutableListOf<Feature>()
    private lateinit var sharedPreferences: SharedPreferences

    fun init(application: Application) {
        sharedPreferences = application.getSharedPreferences(FEATURE_FLIPPING_KEY, Context.MODE_PRIVATE)
        val properties = Properties()
        application.assets.open("feature_flipping.properties").use(properties::load)
        properties.map { it -> features.add(Feature(it.key as String, (it.value as String).toBoolean())) }
        features.map { it -> updateFeaturesWhitSharedPref(it) }
    }

    override fun getFeatures():List<Feature> = features

    override fun updateFeature(feature: Feature) = saveFeatureInSharedPref(feature)

    override fun isFeatureActivated(featureName: String) : Boolean = sharedPreferences.getBoolean(featureName, false)

    private fun saveFeatureInSharedPref(feature: Feature) = sharedPreferences.edit().putBoolean(feature.name, feature.isActivated).apply()

    private fun updateFeaturesWhitSharedPref(feature: Feature) {
        if (!sharedPreferences.contains(feature.name)) {
            saveFeatureInSharedPref(feature)
        } else {
            feature.isActivated = sharedPreferences.getBoolean(feature.name, feature.isActivated)
        }
    }
}

private const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
