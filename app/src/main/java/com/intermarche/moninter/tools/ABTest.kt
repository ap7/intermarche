package com.intermarche.moninter.tools

import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

object ABTest {

    private const val homeShopsSliderKey = "abTestShowHomeShopsSlider"
    private var remoteConfig: RemoteConfigContract? = null

    fun init(remoteConfig: RemoteConfigContract, coroutineScope: CoroutineScope) {
        ABTest.remoteConfig = remoteConfig

        coroutineScope.launch(Dispatchers.IO) {
            remoteConfig.newDataAvailable.collect {
                val remoteConfigBoolean = remoteConfig.getRemoteConfigBoolean(homeShopsSliderKey)
                isAbTestShowHomeShopsSliderEnabled.value = remoteConfigBoolean
            }
        }
    }

    val isAbTestShowHomeShopsSliderEnabled = MutableStateFlow(false)
}
