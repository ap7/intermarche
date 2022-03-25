package com.intermarche.moninter.tools

import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

object ABTest {
    private var remoteConfig: RemoteConfigContract? = null

    fun init(remoteConfig: RemoteConfigContract, coroutineScope: CoroutineScope) {
        this.remoteConfig = remoteConfig

        coroutineScope.launch(Dispatchers.IO) {
            remoteConfig.newDataAvailable.collect {
                isOptimCTACheckoutEnabled =
                    remoteConfig.getRemoteConfigBoolean("abTestOptimCTACheckout")
            }
        }
    }

    var isOptimCTACheckoutEnabled = false
        private set
}
