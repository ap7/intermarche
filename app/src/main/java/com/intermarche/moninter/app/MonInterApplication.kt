package com.intermarche.moninter.app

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
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagTasks
import com.intermarche.moninter.tools.environmentswitch.DynatraceEnvConfig
import com.intermarche.moninter.tools.userfeedback.ApptentiveService
import com.intermarche.moninter.utils.unsafeLazy
import com.jakewharton.threetenabp.AndroidThreeTen
import io.fabric.sdk.android.Fabric
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import timber.log.Timber.DebugTree
import javax.inject.Inject

class MonInterApplication : BuildTypeApplication() {

    val injector by unsafeLazy { DaggerComponentInjector(this) }

    private lateinit var appInitializer: AppInitializer

    override fun onCreate() {
        super.onCreate()
        Fabric.with(this,
                    Crashlytics.Builder().core(
                            CrashlyticsCore.Builder()
                                    .disabled(!BuildConfig.CRASHLYTICS_ENABLED)
                                    .build()
                    ).build())
        Batch.setConfig(Config(BuildConfig.BATCH_API_KEY))
        AndroidThreeTen.init(this)
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())

        appInitializer = AppInitializer()
        appInitializer.init()
        initGlide()
        Fresco.initialize(this)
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

        init {
            injector.appComponent().inject(this)
        }

        fun init() {
            productCategoryRefreshStrategy.refreshProductCategories()
            registerActivityLifecycleCallbacks(AppLifecycleTracker(tagManager))
            registerActivityLifecycleCallbacks(BatchActivityLifecycleHelper())
            initDynatrace()
            initApptentive()
            tagTasks.init()
            cartSyncer.initialize()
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
