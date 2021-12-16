package com.intermarche.moninter.featureflipping

import android.content.SharedPreferences
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.i_annotation.FeatureFlippingSource
import com.intermarche.moninter.featureflipping.BuildConfig


@FeatureFlippingSource(source = BuildConfig.FF_FILENAME)
object FeatureFlippingLocal : FeatureFlipping {


    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()
    var isTesting: Boolean = false

    fun init(sharedPreferences: SharedPreferences) {
        FeatureFlippingLocal.sharedPreferences = sharedPreferences
        if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
            resetFeatureFlippingSharedPref()
        }
    }

    fun initAppFeaturesList(features: List<Feature>) {
        val mutableListFeature = mutableListOf<Feature>()
        mutableListFeature.addAll(features)
        if (BuildConfig.DEBUG){
            val remoteIds = features.map { it.id }
            mutableListFeature.addAll(FeatureFlippingConfig.defaultValues.filter { it.id !in remoteIds })
        }
        appFeatures = mutableListFeature.toList()
        syncSharedPreferences()
    }

    fun resetFeatureFlippingSharedPref() {
        sharedPreferences.edit().clear().apply()
    }


    private fun getDefaultFeatureValue(featureId: String): Boolean? {
        return FeatureFlippingConfig.defaultValues.firstOrNull { it.id == featureId }?.isEnabled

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
