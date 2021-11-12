package com.intermarche.moninter.tools.debugger

import okhttp3.Interceptor

internal class DebugNetworkProviderImpl : DebugNetworkProvider {
    override fun getDebugInterceptorOrNull(): Interceptor? = null
}
