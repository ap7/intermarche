package com.intermarche.moninter.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.adjust.sdk.Adjust
import com.batch.android.Batch
import com.batch.android.Batch.Messaging
import com.batch.android.Batch.Messaging.LifecycleListener2
import com.batch.android.BatchActivityLifecycleHelper
import com.batch.android.BatchInAppMessage
import com.batch.android.BatchModalContent
import com.batch.android.Config
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.ConsentManager
import com.intermarche.moninter.tools.NetworkStateMonitor
import com.intermarche.moninter.tools.wording.PhilologyRepositoryImp
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.utils.cacheFlutterEngine
import com.jcminarro.philology.Philology
import com.jcminarro.philology.PhilologyInterceptor
import com.jcminarro.philology.PhilologyRepository
import com.jcminarro.philology.PhilologyRepositoryFactory
import io.github.inflationx.viewpump.ViewPump
import java.util.Locale
import javax.inject.Inject
import org.threeten.bp.LocalDate
import timber.log.Timber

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

    lateinit var placesClient: PlacesClient

    var isUsabillaInitialized: Boolean = false

    private var isAppRunning: Boolean = false

    @Inject
    lateinit var tagManager: TagManager

    private val tokenReceiver = ITMTokenReceiver()
    override fun onCreate() {
        super.onCreate()
        MonInterApplication.resources = resources
        NetworkStateMonitor.init(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                super.onResume(owner)
                isAppRunning = true
            }

            override fun onPause(owner: LifecycleOwner) {
                super.onPause(owner)
                isAppRunning = false
            }
        })
        initBatch()
        WordingServiceImp.init()
        Places.initialize(this, BuildConfig.GOOGLE_PLACES_KEY)
        placesClient = Places.createClient(this)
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
            Batch.getBroadcastPermissionName(this),
            null
        )

        cacheFlutterEngine()
        ConsentManager(this).init()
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

    fun isAppRunning(): Boolean {
        return isAppRunning
    }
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
