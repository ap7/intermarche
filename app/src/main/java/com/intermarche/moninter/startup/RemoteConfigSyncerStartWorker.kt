package com.intermarche.moninter.startup

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.tools.wording.WordingService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.awaitSingle
import timber.log.Timber

class RemoteConfigSyncerStartWorker(
    private val remoteConfigContract: RemoteConfigContract,
    private val remoteConfigSyncer: RemoteConfigSyncer,
    private val exceptionReporter: ExceptionReporter,
) : DefaultLifecycleObserver {

    private var startObserving: Boolean = false
    private var observeStarted: Boolean = false

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Timber.e("RemoteConfigSyncerStartWorker onStart")
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            remoteConfigContract.fetchRemoteConfigDataBlocking()
        }
        if (startObserving && !observeStarted) {
            observeFetchRemoteConfig()
        }
    }

    fun setup(lifecycle: Lifecycle) {
        startObserving = true
        lifecycle.addObserver(this)
    }

    private fun observeFetchRemoteConfig() {
        Timber.e("observeFetchRemoteConfig started")
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            remoteConfigContract.onFetchFinished.collectLatest {
                if (it.getOrNull() == true) {
                    remoteConfigSyncer.doSync()
                } else {
                    it.exceptionOrNull()?.let { error ->
                        // Look in the cause, because throwable is always hiden type
                        // com.google.firebase.remoteconfig.FirebaseRemoteConfigClientException
                        when (error.cause) {
                            // Means no network, nothing to report.
                            is java.net.SocketTimeoutException,
                            is java.net.UnknownHostException,
                            is javax.net.ssl.SSLHandshakeException,
                            -> {
                            }

                            else -> exceptionReporter.reportException(error)
                        }
                    }
                }
            }
        }
        observeStarted = true
    }
}

class RemoteConfigSyncer(
    private val featureFlippingRepository: FeatureFlippingRepository,
    private val getRemoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase,
) {
    suspend fun doSync(backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO) {
        getRemoteOrderStatusConfigUseCase.execute()
        WordingService.syncWording()
        val appFeature = featureFlippingRepository.fetchAppFeatures()
            .onErrorReturn { FeatureFlippingConfig.defaultValues }.awaitSingle()
        FeatureFlippingLocal.initAppFeaturesList(appFeature, backgroundDispatcher)
    }
}
