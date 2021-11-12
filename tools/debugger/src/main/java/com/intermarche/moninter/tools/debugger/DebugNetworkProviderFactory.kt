package com.intermarche.moninter.tools.debugger

class DebugNetworkProviderFactory {
    fun create(): DebugNetworkProvider = DebugNetworkProviderImpl()
}
