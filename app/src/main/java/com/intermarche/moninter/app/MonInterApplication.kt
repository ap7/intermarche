package com.intermarche.moninter.app

import com.batch.android.Batch
import com.batch.android.BatchActivityLifecycleHelper
import com.batch.android.Config
import com.bumptech.glide.request.target.ViewTarget
import com.crashlytics.android.Crashlytics
import com.crashlytics.android.core.CrashlyticsCore
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.utils.unsafeLazy
import com.jakewharton.threetenabp.AndroidThreeTen
import io.fabric.sdk.android.Fabric
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import timber.log.Timber.DebugTree
import javax.inject.Inject

class MonInterApplication : BuildTypeApplication() {

    val injector by unsafeLazy { DaggerComponentInjector(this) }

    override fun onCreate() {
        super.onCreate()
        Fabric.with(this,
                    Crashlytics.Builder().core(
                            CrashlyticsCore.Builder()
                                    .disabled(!BuildConfig.CRASHLYTICS_ENABLED)
                                    .build()
                    ).build())
        Batch.setConfig(Config(BuildConfig.BATCH_API_KEY).setCanUseAdvertisingID(false))
        AndroidThreeTen.init(this)
        ItmSchedulers.init(mainThread = AndroidSchedulers.mainThread())
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())
        AppInitializer().init()
        initGlide()
    }

    inner class AppInitializer {
        @Inject lateinit var productCategoryRefreshStrategy: ProductCategoryRefreshStrategy
        @Inject lateinit var tagManager: TagManager

        init {
            injector.appComponent().inject(this)
        }

        fun init() {
            productCategoryRefreshStrategy.refreshProductCategories()
            registerActivityLifecycleCallbacks(AppLifecycleTracker(tagManager))
            registerActivityLifecycleCallbacks(BatchActivityLifecycleHelper())
        }
    }

    private fun initGlide() {
        ViewTarget.setTagId(R.id.glide_tag)
    }

}
