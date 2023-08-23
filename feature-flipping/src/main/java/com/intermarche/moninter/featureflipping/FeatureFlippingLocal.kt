package com.intermarche.moninter.featureflipping

import android.content.SharedPreferences
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.iannotation.Feature
import com.intermarche.moninter.iannotation.FeatureFlippingSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@FeatureFlippingSource(source = BuildConfig.FF_FILENAME)
object FeatureFlippingLocal : FeatureFlipping {

    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()
    var isTesting: Boolean = false
    private val featureState: MutableMap<String, MutableStateFlow<Boolean>> = mutableMapOf()

    fun init(sharedPreferences: SharedPreferences) {
        FeatureFlippingLocal.sharedPreferences = sharedPreferences
        if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
            resetFeatureFlippingSharedPref()
        }
    }

    fun initAppFeaturesList(
        features: List<Feature>,
        backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ) {
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            withContext(backgroundDispatcher) {
                val mutableListFeature = mutableListOf<Feature>()
                mutableListFeature.addAll(features)
                if (BuildConfig.DEBUG) {
                    val remoteIds = features.map { it.id }
                    mutableListFeature.addAll(
                        FeatureFlippingConfig.defaultValues.filter { it.id !in remoteIds },
                    )
                }
                appFeatures = mutableListFeature.toList()
                syncSharedPreferences()
                appFeatures.forEach { feature ->
                    featureState[feature.id]?.update {
                        isFeatureActivated(feature.id)
                    } ?: kotlin.run {
                        featureState[feature.id] = MutableStateFlow(feature.isEnabled)
                    }
                }
            }
        }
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

    override fun updateFeature(featureId: String, isEnabled: Boolean) {
        sharedPreferences.edit().putBoolean(featureId, isEnabled).apply()
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                featureState[featureId]?.update {
                    isEnabled
                } ?: kotlin.run {
                    featureState[featureId] = MutableStateFlow(isEnabled)
                }
            }
        }
    }

    override fun isFeatureActivated(featureId: String): Boolean = sharedPreferences.getBoolean(
        featureId,
        appFeatures.firstOrNull { it.id == featureId }?.isEnabled
            ?: if (!isTesting) getDefaultFeatureValue(featureId) ?: false else false,
    )

    suspend fun observeFeatureFlippingState(featureId: String): StateFlow<Boolean>? {
        return withContext(Dispatchers.IO) {
            featureState[featureId] ?: kotlin.run {
                featureState[featureId] = MutableStateFlow(isFeatureActivated(featureId))
                featureState[featureId]?.asStateFlow()
            }
        }
    }
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
