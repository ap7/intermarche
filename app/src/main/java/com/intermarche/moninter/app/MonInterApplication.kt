package com.intermarche.moninter.app

import android.app.Activity
import android.app.Application.ActivityLifecycleCallbacks
import android.os.Bundle
import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustConfig
import com.batch.android.Batch
import com.batch.android.BatchActivityLifecycleHelper
import com.batch.android.Config
import com.bumptech.glide.request.target.ViewTarget
import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.dynatrace.android.agent.Dynatrace
import com.dynatrace.android.agent.comm.CommunicationProblemListener
import com.dynatrace.android.agent.conf.DynatraceConfigurationBuilder
import com.facebook.drawee.backends.pipeline.Fresco
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagTasks
import com.intermarche.moninter.tools.environmentswitch.DynatraceEnvConfig
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.userfeedback.ApptentiveService
import com.intermarche.moninter.utils.unsafeLazy
import com.jakewharton.threetenabp.AndroidThreeTen
import io.fabric.sdk.android.Fabric
import io.reactivex.android.schedulers.AndroidSchedulers
import org.json.JSONObject
import timber.log.Timber
import timber.log.Timber.DebugTree
import javax.inject.Inject

class MonInterApplication : BuildTypeApplication(), ActivityLifecycleCallbacks {
    override fun onActivityPaused(activity: Activity?) {

    }

    override fun onActivityResumed(activity: Activity?) {
    }

    override fun onActivityStarted(activity: Activity?) {
        Timber.e("onActivityStarted AppInit")
        appInitializer.init()
    }

    override fun onActivityDestroyed(activity: Activity?) {
    }

    override fun onActivitySaveInstanceState(activity: Activity?, outState: Bundle?) {
    }

    override fun onActivityStopped(activity: Activity?) {
    }

    override fun onActivityCreated(activity: Activity?, savedInstanceState: Bundle?) {

    }

    val injector by unsafeLazy { DaggerComponentInjector(this) }
    lateinit var placesClient: PlacesClient

    private lateinit var appInitializer: AppInitializer

    override fun onCreate() {
        super.onCreate()
        Fabric.with(this,
                    Crashlytics.Builder().core(
                            CrashlyticsCore.Builder()
                                    .build()
                    ).build())
        Batch.setConfig(Config(BuildConfig.BATCH_API_KEY))
        Places.initialize(this, BuildConfig.GOOGLE_PLACES_KEY)
        placesClient = Places.createClient(this)

        initBatch()

        Places.initialize(this, BuildConfig.GOOGLE_PLACES_KEY)
        placesClient = Places.createClient(this)
        AndroidThreeTen.init(this)
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())
        LocalFeatureFlipping.init(this)


        try {
            initGlide()
            Fresco.initialize(this)

        } catch (e: Exception) {
            Timber.e(e.toString())
        }
        appInitializer = AppInitializer()
        registerActivityLifecycleCallbacks(this)
        appInitializer.tagManager.setBatchDoNotDisturbMode(true)

    }

    private fun initBatch(){
        Batch.setConfig(Config(BuildConfig.BATCH_API_KEY))
        Batch.Push.setSmallIconResourceId(R.drawable.push_icon)
        Batch.Push.setNotificationsColor(R.color.intermarche_black)
    }


    override fun onTerminate() {
        appInitializer.tearDown()
        super.onTerminate()
    }

    inner class AppInitializer {
        @Inject lateinit var productCategoryRefreshStrategy: ProductCategoryRefreshStrategy
        @Inject lateinit var tagManager: TagManager
        @Inject lateinit var tagTasks: TagTasks
        @Inject lateinit var cartSyncer: ShoppingCartSyncer
        @Inject @JvmField var dynatraceEnvConfig: DynatraceEnvConfig? = null
        @Inject lateinit var apptentiveService: ApptentiveService
        var isInitialized = false

        init {
            injector.appComponent().inject(this)
        }

        fun init() {
            if (!isInitialized) {
                productCategoryRefreshStrategy.refreshProductCategories()
                registerActivityLifecycleCallbacks(AppLifecycleTracker(tagManager))
                registerActivityLifecycleCallbacks(BatchActivityLifecycleHelper())
                initDynatrace()
                initApptentive()
                initAdjust()
                tagTasks.init()
                cartSyncer.initialize()
                isInitialized = true
            }
        }

        @Suppress("ConstantConditionIf")
        private fun initApptentive() {
            apptentiveService.start(this@MonInterApplication)
        }

        @Suppress("ConstantConditionIf")
        private fun initDynatrace() {
            if (!BuildConfig.DYNATRACE_ENABLED) return

            dynatraceEnvConfig?.let {
                Dynatrace.startup(this@MonInterApplication,
                                  DynatraceConfigurationBuilder(it.dynatraceAppId, it.dynatraceEnvId, it.dynatraceCluster, true)
                                          .withCommunicationProblemListener(object : CommunicationProblemListener {
                                              override fun onFailure(p0: Int, p1: String?, p2: String?) {
                                                  Timber.e("Dynatrace failure : $p0::$p1::$p2")
                                              }

                                              override fun onError(p0: Throwable?) {
                                                  Timber.e(p0, "Dynatrace failure")
                                              }
                                          })
                                          .withCrashReporting(true)
                                          .loadDefaultProperties(this@MonInterApplication)
                                          .withDebugLogging(BuildConfig.DEBUG)
                                          .buildConfiguration())
                Timber.d("Dynatrace Started EnvId : ${it.dynatraceEnvId} ")
            }
        }

        @Suppress("ConstantConditionIf")
        private fun initAdjust() {
            val appToken = BuildConfig.ADJUST_TOKEN
            val environment = if (BuildConfig.ADJUST_PRODUCTION_ENABLED) AdjustConfig.ENVIRONMENT_PRODUCTION
            else AdjustConfig.ENVIRONMENT_SANDBOX
            val config = AdjustConfig(this@MonInterApplication, appToken, environment)
            config.setOnAttributionChangedListener { attribution ->

                // Get Adjust properties
                val adjustData = JSONObject()
                adjustData.put("network", attribution.network)
                adjustData.put("campaign", attribution.campaign)
                adjustData.put("adGroup", attribution.adgroup)
                adjustData.put("creative", attribution.creative)

                tagManager.sendDownloadInfo(adjustData)
            }

            Adjust.onCreate(config)

            registerActivityLifecycleCallbacks(AdjustLifecycleCallbacks())
        }

        fun tearDown() {
            tagTasks.tearDown()
            productCategoryRefreshStrategy.tearDown()
            cartSyncer.terminate()
        }
    }

    private fun initGlide() {
        ViewTarget.setTagId(R.id.glide_tag)
    }


}

private class AdjustLifecycleCallbacks : ActivityLifecycleCallbacks {
    override fun onActivityStarted(p0: Activity?) {}

    override fun onActivityDestroyed(p0: Activity?) {}

    override fun onActivitySaveInstanceState(p0: Activity?, p1: Bundle?) {}

    override fun onActivityStopped(p0: Activity?) {}

    override fun onActivityCreated(p0: Activity?, p1: Bundle?) {}

    override fun onActivityResumed(activity: Activity) {
        Adjust.onResume()
    }

    override fun onActivityPaused(activity: Activity) {
        Adjust.onPause()
    }
}
