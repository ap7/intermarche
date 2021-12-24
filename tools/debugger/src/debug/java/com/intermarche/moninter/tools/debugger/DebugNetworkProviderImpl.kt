package com.intermarche.moninter.tools.debugger

import com.facebook.flipper.android.AndroidFlipperClient
import com.facebook.flipper.plugins.network.FlipperOkhttpInterceptor
import com.facebook.flipper.plugins.network.NetworkFlipperPlugin
import okhttp3.Interceptor

internal class DebugNetworkProviderImpl : DebugNetworkProvider {
    override fun getDebugInterceptorOrNull(): Interceptor? =
        AndroidFlipperClient.getInstanceIfInitialized()?.let { flipperClient ->
            FlipperOkhttpInterceptor(flipperClient.getPlugin(NetworkFlipperPlugin.ID))
        }
}
