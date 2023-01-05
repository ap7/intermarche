package com.intermarche.moninter.tools

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.statup.StartAppWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ABTest(private val remoteConfig: RemoteConfigContract) : StartAppWorker() {

    override fun startupWork() {
        ProcessLifecycleOwner.get().lifecycleScope.launch(Dispatchers.IO) {
            remoteConfig.newDataAvailable.collect {
                val remoteConfigBoolean =
                    remoteConfig.getRemoteConfigBoolean(Companion.homeShopsSliderKey)
                isAbTestShowHomeShopsSliderEnabled.value = remoteConfigBoolean
            }
        }
    }

    override fun clear() {
        // Nothing to Do
    }

    val isAbTestShowHomeShopsSliderEnabled = MutableStateFlow(false)

    companion object {
        private const val homeShopsSliderKey = "abTestShowHomeShopsSlider"
    }
}
