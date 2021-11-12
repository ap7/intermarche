package com.intermarche.moninter.tools.debugger

import okhttp3.Interceptor

interface DebuggerTool {
    fun initDebugTools()
}

interface DebugNetworkProvider {
    fun getDebugInterceptorOrNull(): Interceptor?
}
