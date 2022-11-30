package com.intermarche.moninter.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application.ActivityLifecycleCallbacks
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Resources
import android.os.Bundle
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.adjust.sdk.Adjust
import com.adjust.sdk.AdjustConfig
import com.batch.android.Batch
import com.batch.android.Batch.Messaging
import com.batch.android.Batch.Messaging.LifecycleListener2
import com.batch.android.BatchActivityLifecycleHelper
import com.batch.android.BatchInAppMessage
import com.batch.android.BatchModalContent
import com.batch.android.Config
import com.bumptech.glide.request.target.ViewTarget
import com.dynatrace.android.agent.Dynatrace
import com.dynatrace.android.agent.comm.CommunicationProblemListener
import com.dynatrace.android.agent.conf.DynatraceConfigurationBuilder
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.PixieTagManager
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.Purposes.CONTENT_PERSONALIZED
import com.intermarche.moninter.app.data.ProductCategoryRefreshStrategy
import com.intermarche.moninter.app.data.SmartConsoRefreshStrategy
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.StartAppWorker
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FEATURE_FLIPPING_KEY
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.ABTest
import com.intermarche.moninter.tools.NetworkStateMonitor
import com.intermarche.moninter.tools.analytics.TagTasks
import com.intermarche.moninter.tools.auth.ManageAuthUseCase
import com.intermarche.moninter.tools.environmentswitch.DynatraceEnvConfig
import com.intermarche.moninter.tools.wording.PhilologyRepositoryImp
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.utils.cacheFlutterEngine
import com.intermarche.moninter.utils.unsafeLazy
import com.jakewharton.threetenabp.AndroidThreeTen
import com.jcminarro.philology.Philology
import com.jcminarro.philology.PhilologyInterceptor
import com.jcminarro.philology.PhilologyRepository
import com.jcminarro.philology.PhilologyRepositoryFactory
import com.usabilla.sdk.ubform.Usabilla
import com.usabilla.sdk.ubform.UsabillaReadyCallback
import io.didomi.sdk.Didomi
import io.didomi.sdk.DidomiInitializeParameters
import io.didomi.sdk.events.ConsentChangedEvent
import io.didomi.sdk.events.EventListener
import io.github.inflationx.viewpump.ViewPump
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.GlobalScope
import org.json.JSONObject
import org.threeten.bp.LocalDate
import timber.log.Timber
import timber.log.Timber.DebugTree

class MonInterApplication : BuildTypeApplication() {
    companion object {
        const val SHOW_RATING_POPUP = "show_rating_popup"
        const val RATING_POPUP_TITLE = "notation"
        const val CONSENT_KEY = "IABTCF_TCString"
        const val PROSPECTUS_ENGINE = "prospectus_engine"

        internal lateinit var resources: Resources

        // This Helper use a static instance of MonInterApplication to get string resources without
        // requiring context argument.
        fun getStringI18N(@StringRes stringRes: Int): String {
            return WordingServiceImp.getStringI18N(resources, stringRes)
        }

        fun getStringI18N(@StringRes stringRes: Int, vararg formatArgs: Any): String {
            return WordingServiceImp.getStringI18N(resources, stringRes, *formatArgs)
        }

        fun getQuantityStringI18N(@PluralsRes pluralsRes: Int, quantity: Int): String {
            return WordingServiceImp.getQuantityStringI18N(resources, pluralsRes, quantity)
        }

        fun getQuantityStringI18N(
            @PluralsRes pluralsRes: Int,
            quantity: Int,
            vararg formatArgs: Any
        ): String {
            return WordingServiceImp.getQuantityStringI18N(
                resources,
                pluralsRes,
                quantity,
                *formatArgs
            )
        }

        fun getCurrentMonthLabel(): String {
            val currentMonth = LocalDate.now().monthValue - 1
            return resources.getStringArray(R.array.months)[currentMonth]
        }
    }

    val injector by unsafeLazy { DaggerComponentInjector(this) }
    lateinit var placesClient: PlacesClient

    private val appInitializer: AppInitializer by lazy { AppInitializer() }
    private val lifecycleInterceptor = LifeCycleInterceptor()

    var isUsabillaInitialized: Boolean = false

    val vendors = enumValues<Vendors>()
    val purposes = enumValues<Purposes>()

    private val tokenReceiver = ITMTokenReceiver()
    override fun onCreate() {
        super.onCreate()
        MonInterApplication.resources = resources
        NetworkStateMonitor.init(this)
        registerActivityLifecycleCallbacks(lifecycleInterceptor)
        initBatch()
        WordingServiceImp.init(injector)

        Places.initialize(this, BuildConfig.GOOGLE_PLACES_KEY)
        placesClient = Places.createClient(this)
        AndroidThreeTen.init(this)
        if (BuildConfig.DEBUG) Timber.plant(DebugTree())
        FeatureFlippingLocal.init(getSharedPreferences(FEATURE_FLIPPING_KEY, Context.MODE_PRIVATE))

        try {
            initGlide()
        } catch (e: Exception) {
            Timber.e(e.toString())
        }

        Philology.init(object : PhilologyRepositoryFactory {
            val repository by lazy { PhilologyRepositoryImp(this@MonInterApplication) }
            override fun getPhilologyRepository(locale: Locale): PhilologyRepository {
                return repository
            }
        })

        ViewPump.init(ViewPump.builder().addInterceptor(PhilologyInterceptor).build())

        registerReceiver(
            tokenReceiver,
            IntentFilter(Batch.ACTION_REGISTRATION_IDENTIFIER_OBTAINED),
            Batch.getBroadcastPermissionName(this), null
        )
        cacheFlutterEngine()
        initDidomi()
    }

    private fun initDidomi() {
        if (FeatureFlippingConfig.isDidomiEnabled() && !Didomi.getInstance().isInitialized) {
            val didomi = Didomi.getInstance()
            kotlin.runCatching {
                val didomiParams = DidomiInitializeParameters(
                    apiKey = BuildConfig.Didomi_KEY,
                    disableDidomiRemoteConfig = false
                )
                didomi.initialize(
                    application = this, parameters = didomiParams
                )
                didomi.onReady {
                    if (didomi.shouldConsentBeCollected()) {
                        addDidomiConsentListener()
                    }
                    loadVendorsAndPurposes()
                }
            }.onFailure {
                Timber.e("Error while initializing the Didomi SDK ${it.message}")
                enableVendorsInCaseDidomiOff()
            }
        } else {
            enableVendorsInCaseDidomiOff()
        }
    }

    fun initApp() {
        appInitializer.initApp()
    }

    private fun initBatch() {
        Batch.setConfig(Config(BuildConfig.BATCH_API_KEY))
        Messaging.setDoNotDisturbEnabled(true)
        Messaging.setLifecycleListener(object : LifecycleListener2 {
            override fun onBatchMessageShown(p0: String?) {
            }

            override fun onBatchInAppMessageReady(inApp: BatchInAppMessage): Boolean {
                if (!FeatureFlippingConfig.isAppRatingPopupEnabled()) return false
                val content = inApp.content
                if (content is BatchModalContent) {
                    return if (content.title == RATING_POPUP_TITLE) {
                        LocalBroadcastManager.getInstance(this@MonInterApplication)
                            .sendBroadcast(Intent(SHOW_RATING_POPUP))
                        true
                    } else {
                        false
                    }
                }
                return false
            }

            override fun onBatchMessageClosed(p0: String?) {
            }
        })
        registerActivityLifecycleCallbacks(BatchActivityLifecycleHelper())
        Batch.Push.setSmallIconResourceId(R.drawable.push_icon)
        Batch.Push.setNotificationsColor(ContextCompat.getColor(this, R.color.red500))
    }

    override fun onTerminate() {
        appInitializer.tearDown()
        super.onTerminate()
    }

    private fun enableVendorsInCaseDidomiOff() {
        appInitializer.initAdjust()
        DidomiFeatureFlipping.luckyCartEnabled = true
    }

    private fun addDidomiConsentListener() {
        val didomi = Didomi.getInstance()
        val singleChangeListener = object : EventListener() {
            override fun consentChanged(event: ConsentChangedEvent) {
                super.consentChanged(event)
                loadVendorsAndPurposes()
                didomi.removeEventListener(this)
            }
        }
        didomi.addEventListener(singleChangeListener)
    }

    private fun loadVendorsAndPurposes() {
        vendors.forEach {
            when (it) {
                Vendors.Lucky_cart -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.luckyCartEnabled = true
                    }
                }
                Vendors.GoogleAnalytics -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.googleAnalyticsEnabled = true
                    }
                }
                Vendors.FaceBook -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.Content_Square -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.contentSquareEnabled = true
                    }
                }
                Vendors.Capital_Data -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.AB_Tasty -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                    }
                }
                Vendors.Adjust -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        appInitializer.initAdjust()
                        DidomiFeatureFlipping.adjustEnabled = true
                    }
                }
                Vendors.Google -> {
                }
                Vendors.DMP -> {
                    checkDidomiConsentAndInit(it.idDidomi) {
                        DidomiFeatureFlipping.dmpEnabled = true
                    }
                }
            }
        }
        purposes.forEach {
            when (it) {
                CONTENT_PERSONALIZED -> {
                    checkDidomiConsentAndInit(it.idDidomi, isForPurpose = true) {
                        DidomiFeatureFlipping.contentPersonalizedEnabled = true
                    }
                }
            }
        }
    }

    private fun checkDidomiConsentAndInit(
        idDidomi: String,
        isForPurpose: Boolean = false,
        initConsent: () -> Unit
    ) {
        val didomi = Didomi.getInstance()
        val status: Boolean = if (isForPurpose) {
            didomi.userStatus.purposes.consent.enabled.any { it == idDidomi }
        } else {
            didomi.userStatus.vendors.globalConsent.enabled.any { it == idDidomi }
        }
        if (status) {
            initConsent.invoke()
        }
    }

    @SuppressLint("CheckResult")
    inner class AppInitializer {
        @Inject
        lateinit var manageAuthUseCase: ManageAuthUseCase

        @Inject
        lateinit var productCategoryRefreshStrategy: ProductCategoryRefreshStrategy

        @Inject
        lateinit var tagManager: TagManager

        @Inject
        lateinit var tagTasks: TagTasks

        @Inject
        lateinit var cartSyncer: ShoppingCartSyncer

        @Inject
        lateinit var cartsSyncerUseCase: CartsSyncerUseCase

        @Inject
        @JvmField
        var dynatraceEnvConfig: DynatraceEnvConfig? = null

        @Inject
        lateinit var smartConsoRefreshStrategy: SmartConsoRefreshStrategy

        @Inject
        lateinit var pixieTagManager: PixieTagManager

        @Inject
        lateinit var remoteConfigContract: RemoteConfigContract

        private var isAppInitialized = false
        private var adjustInitialized = false
        private val startAppWorkers = mutableListOf<StartAppWorker>()

        init {
            injector.appComponent().inject(this)
        }

        fun initApp() {
            if (isAppInitialized) {
                return
            }
            startAppWorkers.apply {
                add(productCategoryRefreshStrategy)
                add(tagTasks)
                add(cartSyncer)
                add(smartConsoRefreshStrategy)
                forEach {
                    it.work()
                }
            }
            registerActivityLifecycleCallbacks(AppLifecycleTracker(tagManager))
            initDynatrace()
            pixieTagManager.initialisation()
            tagManager.initDataLayer()
            if (FeatureFlippingConfig.isUsabillaIdEnabled()) {
                Usabilla.initialize(
                    this@MonInterApplication, BuildConfig.USABILLA_APP_ID, null,
                    object : UsabillaReadyCallback {
                        override fun onUsabillaInitialized() {
                            Timber.i("Usabilla initialized")
                            isUsabillaInitialized = true
                        }
                    }
                )
                Usabilla.debugEnabled = BuildConfig.DEBUG
            }

            ABTest.init(remoteConfigContract, GlobalScope)
            isAppInitialized = true
        }

        @Suppress("ConstantConditionIf")
        private fun initDynatrace() {
            if (!BuildConfig.DYNATRACE_ENABLED) return
            dynatraceEnvConfig?.let {
                Dynatrace.startup(
                    this@MonInterApplication,
                    DynatraceConfigurationBuilder(
                        it.dynatraceAppId,
                        it.dynatraceEnvId,
                        it.dynatraceCluster,
                        true
                    )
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
                        .buildConfiguration()
                )
                Timber.d("Dynatrace Started EnvId : ${it.dynatraceEnvId} ")
            }
        }

        @Suppress("ConstantConditionIf")
        fun initAdjust() {
            // for Didomi
            if (adjustInitialized) {
                return
            }
            val appToken = BuildConfig.ADJUST_TOKEN
            val environment =
                if (BuildConfig.ADJUST_PRODUCTION_ENABLED) AdjustConfig.ENVIRONMENT_PRODUCTION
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
            lifecycleInterceptor.addAdjustCycles()
            adjustInitialized = true
        }

        fun tearDown() {
            unregisterReceiver(tokenReceiver)
            startAppWorkers.forEach {
                it.tearDown()
            }
        }
    }

    private fun initGlide() {
        ViewTarget.setTagId(R.id.glide_tag)
    }

    fun isAppRunning(source: Context): Boolean {
        val runningActivitiesNumber = lifecycleInterceptor.runningActivitiesCount
        return if (source is Activity) {
            runningActivitiesNumber > 1
        } else {
            runningActivitiesNumber > 0
        }
    }
}

private class LifeCycleInterceptor : ActivityLifecycleCallbacks {

    private var isAdjustCyclesEnabled = false
    var runningActivitiesCount = 0
        private set

    fun addAdjustCycles() {
        isAdjustCyclesEnabled = true
    }

    override fun onActivityStarted(activity: Activity) {
    }

    override fun onActivityDestroyed(activity: Activity) {
        --runningActivitiesCount
    }

    override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {}

    override fun onActivityStopped(activity: Activity) {
    }

    override fun onActivityCreated(activity: Activity, p1: Bundle?) {
        ++runningActivitiesCount
    }

    override fun onActivityResumed(activity: Activity) {
        if (isAdjustCyclesEnabled) {
            Adjust.onResume()
        }
    }

    override fun onActivityPaused(activity: Activity) {
        if (isAdjustCyclesEnabled) {
            Adjust.onPause()
        }
    }
}

enum class Vendors(val idDidomi: String) {
    Lucky_cart("c:luckycart-LJbPFrSj"),
    Google("google"),
    GoogleAnalytics("c:googleana-rJxzcc63"),
    FaceBook("facebook"),
    Content_Square("c:contentsquare"),
    Capital_Data("c:capitalda-pHwaTZQJ"),
    AB_Tasty("c:abtasty-iGwQfEXM"),
    Adjust("c:adjustad4-B7mnaLDj"),
    DMP("284")
}

enum class Purposes(val idDidomi: String) {
    CONTENT_PERSONALIZED("select_personalized_content")
}

class ITMTokenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null) {
            val provider = intent.getStringExtra(Batch.EXTRA_REGISTRATION_PROVIDER_NAME)
            val identifier = intent.getStringExtra(Batch.EXTRA_REGISTRATION_IDENTIFIER)
            Timber.i("ITMTokenReceiver: Got registration (from provider $provider): $identifier")

            if (DidomiFeatureFlipping.adjustEnabled) {
                Adjust.setPushToken(identifier, context)
            }
        }
    }
}
