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
import java.util.Collections

@FeatureFlippingSource(source = BuildConfig.FF_FILENAME)
object FeatureFlippingLocal : FeatureFlipping {

    private lateinit var sharedPreferences: SharedPreferences
    var appFeatures: List<Feature> = emptyList()
    var isTesting: Boolean = false
    private val featureState: MutableMap<String, MutableStateFlow<Boolean>> =
        Collections.synchronizedMap(
            mutableMapOf(),
        )

    // shared Pref is only used in case of build debug

    fun init(sharedPreferences: SharedPreferences) {
        FeatureFlippingLocal.sharedPreferences = sharedPreferences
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

    // Only in case of DEBUG BUILD In order de reset to
    fun resetFeatureFlippingSharedPref() {
        sharedPreferences.edit().clear().apply()
    }

    private fun getDefaultFeatureValue(featureId: String): Boolean {
        return if (isTesting) {
            false
        } else {
            appFeatures.firstOrNull { it.id == featureId }?.isEnabled
                ?: FeatureFlippingConfig.defaultValues.firstOrNull { it.id == featureId }?.isEnabled
                ?: false
        }
    }

    override fun updateFeature(featureId: String, isEnabled: Boolean) {
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (isSharedPrefNeeded()) {
                    sharedPreferences.edit().putBoolean(featureId, isEnabled).apply()
                }
                featureState[featureId]?.update {
                    isEnabled
                } ?: kotlin.run {
                    featureState[featureId] = MutableStateFlow(isEnabled)
                }
            }
        }
    }

    override fun isFeatureActivated(featureId: String): Boolean =
        if (isSharedPrefNeeded()) {
            sharedPreferences.getBoolean(
                featureId,
                getDefaultFeatureValue(featureId),
            )
        } else {
            getDefaultFeatureValue(featureId)
        }

    suspend fun observeFeatureFlippingState(featureId: String): StateFlow<Boolean>? {
        return withContext(Dispatchers.IO) {
            featureState[featureId] ?: kotlin.run {
                featureState[featureId] = MutableStateFlow(isFeatureActivated(featureId))
                featureState[featureId]?.asStateFlow()
            }
        }
    }

    private fun isSharedPrefNeeded(): Boolean {
        if (!BuildConfig.DEBUG) return false
        return BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
    }
}

const val FEATURE_FLIPPING_KEY = "FEATURE_FLIPPING"
