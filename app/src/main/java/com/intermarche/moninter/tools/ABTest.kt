package com.intermarche.moninter.tools

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.statup.StartAppWorker
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

class ABTest(
    private val remoteConfig: RemoteConfigContract,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : StartAppWorker() {

    private suspend fun updateDate() {
        val remoteConfigBoolean = remoteConfig.getRemoteConfigBoolean(homeShopsSliderKey)
        isAbTestShowHomeShopsSliderEnabled.value = remoteConfigBoolean
    }

    val isAbTestShowHomeShopsSliderEnabled = MutableStateFlow(false)

    companion object {
        private const val homeShopsSliderKey = "abTestShowHomeShopsSlider"
    }

    override fun startupWork() {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            remoteConfig.onFetchFinished.filter { it.isSuccess }.collectLatest {
                updateDate()
            }
        }
    }

    override fun clear() {
        // NOTHING TO DO
    }
}
