package  com.intermarche.moninter.tools.debugger

import android.app.Application
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.os.StrictMode.VmPolicy
import androidx.annotation.MainThread
import androidx.preference.PreferenceManager
import com.facebook.flipper.android.AndroidFlipperClient
import com.facebook.flipper.plugins.databases.DatabasesFlipperPlugin
import com.facebook.flipper.plugins.inspector.DescriptorMapping
import com.facebook.flipper.plugins.inspector.InspectorFlipperPlugin
import com.facebook.flipper.plugins.leakcanary2.FlipperLeakListener
import com.facebook.flipper.plugins.leakcanary2.LeakCanary2FlipperPlugin
import com.facebook.flipper.plugins.network.NetworkFlipperPlugin
import com.facebook.flipper.plugins.sharedpreferences.SharedPreferencesFlipperPlugin
import com.facebook.soloader.SoLoader
import leakcanary.LeakCanary


internal class DebuggerToolImpl(private val application: Application) : DebuggerTool {

    companion object {

        private const val FLIPPER_PREFERENCE_KEY = "flipper_key"
        private const val LEAKCANARY_PREFERENCE_KEY = "leakcanary_key"
        private const val STRICT_MODE_PREFERENCE_KEY = "strict_mode_key"
    }

    private val preference by lazy {
        PreferenceManager.getDefaultSharedPreferences(application.applicationContext)
    }
    private val isStrictModeEnabled by lazy {
        preference.getBoolean(STRICT_MODE_PREFERENCE_KEY, false)
    }
    private val isFlipperEnabled by lazy {
        preference.getBoolean(FLIPPER_PREFERENCE_KEY, false)
    }
    private val isLeakCanaryEnabled by lazy {
        preference.getBoolean(LEAKCANARY_PREFERENCE_KEY, false)
    }

    @MainThread
    override fun initDebugTools() {
        configureLeakCanary()
        configureFlipper()
        configureStrictMode()

    }

    private fun configureFlipper() {
        if (isFlipperEnabled) {
            SoLoader.init(application, false)
            val client = AndroidFlipperClient.getInstance(application)
            client.addPlugin(InspectorFlipperPlugin(application, DescriptorMapping.withDefaults()))
            client.addPlugin(DatabasesFlipperPlugin(application))
            client.addPlugin(NetworkFlipperPlugin())
            client.addPlugin(SharedPreferencesFlipperPlugin(application))
            if (isLeakCanaryEnabled) {
                LeakCanary.config = LeakCanary.config.copy(onHeapAnalyzedListener = FlipperLeakListener())
                client.addPlugin(LeakCanary2FlipperPlugin())
            }
            client.start()
        }
    }

    private fun configureLeakCanary() {
        LeakCanary.config = LeakCanary.config.copy(dumpHeap = isLeakCanaryEnabled)
        LeakCanary.showLeakDisplayActivityLauncherIcon(isLeakCanaryEnabled)
    }

    private fun configureStrictMode() {
        if (isStrictModeEnabled) {
            StrictMode.setThreadPolicy(ThreadPolicy.Builder()
                                               .detectAll()
                                               .penaltyLog()
                                               .build())
            StrictMode.setVmPolicy(VmPolicy.Builder()
                                           .detectLeakedSqlLiteObjects()
                                           .detectLeakedClosableObjects()
                                           .penaltyLog()
                                           //.penaltyDeath()
                                           .build())
        }
    }
}