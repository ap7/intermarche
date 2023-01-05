package com.intermarche.moninter.statup

import android.content.Context
import androidx.startup.Initializer
import com.dynatrace.android.agent.Dynatrace
import com.dynatrace.android.agent.comm.CommunicationProblemListener
import com.dynatrace.android.agent.conf.DynatraceConfigurationBuilder
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.tools.environmentswitch.DynatraceEnvConfig
import javax.inject.Inject
import timber.log.Timber

class DynatraceInitializer : Initializer<StartAppWorker> {
    @Inject
    @JvmField
    var dynatraceEnvConfig: DynatraceEnvConfig? = null
    override fun create(context: Context): StartAppWorker {
        DaggerComponentInjector.appComponent().inject(this)
        return object : StartAppWorker() {
            override fun startupWork() {
                if (!BuildConfig.DYNATRACE_ENABLED) return
                dynatraceEnvConfig?.let {
                    Dynatrace.startup(
                        context,
                        DynatraceConfigurationBuilder(
                            it.dynatraceAppId,
                            it.dynatraceEnvId,
                            it.dynatraceCluster,
                            true
                        )
                            .withCommunicationProblemListener(object :
                                    CommunicationProblemListener {
                                    override fun onFailure(p0: Int, p1: String?, p2: String?) {
                                        Timber.e("Dynatrace failure : $p0::$p1::$p2")
                                    }

                                    override fun onError(p0: Throwable?) {
                                        Timber.e(p0, "Dynatrace failure")
                                    }
                                })
                            .withCrashReporting(true)
                            .loadDefaultProperties(context)
                            .withDebugLogging(BuildConfig.DEBUG)
                            .buildConfiguration()
                    )
                    Timber.d("Dynatrace Started EnvId : ${it.dynatraceEnvId} ")
                }
            }

            override fun clear() {
                // Noting to do
            }
        }
    }

    override fun dependencies(): MutableList<Class<out Initializer<*>>> {
        return mutableListOf()
    }
}
