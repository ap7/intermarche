@file:Suppress("TooGenericExceptionCaught")

package com.intermarche.moninter.tools.consent

import android.app.Activity
import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.tools.UserConsentEventListener
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import io.didomi.sdk.Didomi
import io.didomi.sdk.DidomiInitializeParameters
import io.didomi.sdk.events.ConsentChangedEvent
import io.didomi.sdk.events.EventListener
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class DidomiConsentManager(
    application: Application,
    private val didomi: Didomi,
    exceptionReporter: ExceptionReporter,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ConsentManager,
    DefaultLifecycleObserver {
    private var isDidomiInitialized = false
    private val _needToShowConstDialog: MutableStateFlow<Boolean> = MutableStateFlow(false)

    private val userConsentChanged: MutableSharedFlow<Boolean> =
        MutableSharedFlow(replay = 0, extraBufferCapacity = 1, BufferOverflow.DROP_OLDEST)

    override fun needToShowConstDialog(): StateFlow<Boolean> {
        return _needToShowConstDialog
    }

    val userConsentEventListener = UserConsentEventListener {
        userConsentChanged.tryEmit(true)
    }

    override fun checkPurposes(purposes: Purposes): Boolean {
        return listenerPurposes[purposes]?.value ?: false
    }

    override fun showPreferenceNotice(activity: Activity) {
        didomi.takeIf { it.isReady }?.showPreferences(activity as? BaseActivity)
    }

    override fun onUserConsentChanged(): SharedFlow<Boolean> {
        return userConsentChanged
    }

    override fun isConsentRequired(): Boolean {
        return kotlin.runCatching {
            Didomi.getInstance().isConsentRequired
        }.getOrDefault(false)
    }

    private val globalEventListener: EventListener = object : EventListener() {
        override fun consentChanged(event: ConsentChangedEvent) {
            super.consentChanged(event)
            ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
                Vendors.values().forEach { vendor ->
                    listenersVendors[vendor]?.value = checkVendorDidomi(vendor)
                }
                Purposes.values().forEach { purposes ->
                    listenerPurposes[purposes]?.value = checkPurposesDidomi(purposes)
                }
            }
        }
    }

    init {
        if (!isDidomiInitialized) {
            kotlin.runCatching {
                ProcessLifecycleOwner.get().lifecycle.addObserver(this)
                val didomiParams = DidomiInitializeParameters(
                    apiKey = BuildConfig.Didomi_KEY,
                    disableDidomiRemoteConfig = false,
                )
                didomi.initialize(
                    application = application,
                    parameters = didomiParams,
                )
                isDidomiInitialized = true
                didomi.onReady {
                    Timber.d("Didomi Ready")
                    didomi.addEventListener(globalEventListener)
                    didomi.addEventListener(userConsentEventListener)
                    ProcessLifecycleOwner.get().lifecycleScope.launch {
                        listenersVendors.forEach { item ->
                            item.value.update {
                                checkVendorDidomi(item.key)
                            }
                        }
                        listenerPurposes.forEach { item ->
                            item.value.update {
                                checkPurposesDidomi(item.key)
                            }
                        }
                        _needToShowConstDialog.value = didomi.shouldConsentBeCollected()
                    }
                }
            }.onFailure {
                Timber.e(it.toString())
                exceptionReporter.reportException(DidomiInitalisationFailed(it))
            }
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        didomi.takeIf { it.isReady }?.addEventListener(globalEventListener)
        didomi.takeIf { it.isReady }?.addEventListener(userConsentEventListener)
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        didomi.removeEventListener(globalEventListener)
        didomi.removeEventListener(userConsentEventListener)
    }

    private suspend fun checkVendorDidomi(vendor: Vendors): Boolean {
        return withContext(backgroundDispatcher) {
            didomi.takeIf { it.isReady }?.userStatus?.vendors?.consent?.enabled?.any { it == vendor.idVendor }
                ?: false
        }
    }

    private suspend fun checkPurposesDidomi(purposes: Purposes): Boolean {
        return withContext(backgroundDispatcher) {
            didomi.takeIf { it.isReady }?.userStatus?.purposes?.consent?.enabled?.any { it == purposes.idPurpose }
                ?: false
        }
    }

    override fun checkVendor(vendor: Vendors): Boolean {
        return listenersVendors[vendor]?.value ?: false
    }

    private val listenersVendors: Map<Vendors, MutableStateFlow<Boolean>> by lazy {
        buildListener(Vendors.values())
    }

    private val listenerPurposes: Map<Purposes, MutableStateFlow<Boolean>> by lazy {
        buildListener(Purposes.values())
    }

    private fun <T> buildListener(items: Array<T>): Map<T, MutableStateFlow<Boolean>> {
        val mutableMap: MutableMap<T, MutableStateFlow<Boolean>> = mutableMapOf()
        items.forEach { item: T ->
            mutableMap[item] = MutableStateFlow(false)
        }
        return mutableMap.toMap()
    }

    override fun observeVendor(vendor: Vendors): StateFlow<Boolean> {
        return listenersVendors[vendor] ?: MutableStateFlow(false)
    }

    override fun observePurpose(purposes: Purposes): StateFlow<Boolean> {
        return listenerPurposes[purposes] ?: MutableStateFlow(false)
    }
}

class DidomiInitalisationFailed(e: Throwable) : Throwable()
