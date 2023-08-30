package com.intermarche.moninter.ui

import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.system.AppVersionStatusManager
import com.intermarche.moninter.system.UriToIntentMapperFactory
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.utils.HighlightUtils
import io.flutter.embedding.android.FlutterFragmentActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import timber.log.Timber
import javax.inject.Inject

abstract class BaseFlutterActivity : FlutterFragmentActivity() {
    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var tagContext: TagContext

    @Inject
    lateinit var signOutViewModelFactory: SignOutViewModelFactory

    @Inject
    lateinit var onlinePreferences: OnlinePreferences

    @Inject
    lateinit var remoteConfigContract: RemoteConfigContract

    @Inject
    lateinit var featureFlippingRepository: FeatureFlippingRepository

    @Inject
    lateinit var appVersionStatusManager: AppVersionStatusManager

    @Inject
    lateinit var uriToIntentMapperFactory: UriToIntentMapperFactory

    @Inject
    lateinit var highlightUtils: HighlightUtils
    lateinit var screenName: String

    companion object {
        const val CHANNEL_ANALYTICS = "com.intermarche.fluttermodule/analytics"
        const val SET_SCREEN_METHOD = "setScreenName"
        const val UPDATE_DATALAYER_METHOD = "updateDataLayer"
        const val SCREEN_NAME_KEY = "screenName"
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            CHANNEL_ANALYTICS,
        ).setMethodCallHandler { call, result ->
            if (call.method == SET_SCREEN_METHOD) {
                call.argument<String>(SCREEN_NAME_KEY)?.let {
                    screenName = it
                    sendScreenView()
                }
            }
            if (call.method == UPDATE_DATALAYER_METHOD) {
                (call.arguments as? Map<*, *>?)?.let {
                    Timber.e("$it")
                    it.keys.forEach { key ->
                        if (key is String) {
                            tagContext.updateScreenVariables(key, it[key])
                        }
                    }
                }
            }
        }
    }

    private fun sendScreenView() {
        if (::screenName.isInitialized) {
            tagManager.tagScreenView(screenName)
        }
    }

    override fun onResume() {
        super.onResume()
        sendScreenView()
    }
}
